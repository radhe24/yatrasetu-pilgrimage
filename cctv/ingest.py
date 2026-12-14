"""
YatraSetu - All-in-One Cloud Firestore Seeder
Fetches:
  1. Real Indian Railways routes from GitHub (datameet/railways/trains.json)
  2. Real hotels & guest houses around every temple via OpenStreetMap Overpass API
  3. Curated iconic temples, flagship corridor trains, Trust Dharamshalas, buses, flights,
     cab rate card, and Firestore `live_crowd` telemetry.

Total Firestore writes: ~250-350 docs (less than 2% of Spark free daily quota).
"""

import time
import math
import random
import requests
import firebase_admin
from firebase_admin import credentials, firestore

# ============================================================
# CONFIGURATION
# ============================================================
SERVICE_ACCOUNT_FILE = "serviceAccountKey.json"
DATAMEET_TRAINS_URL = "https://raw.githubusercontent.com/datameet/railways/master/trains.json"
OVERPASS_ENDPOINTS = [
    "https://overpass.private.coffee/api/interpreter",
    "https://overpass-api.de/api/interpreter",
]

# Maps Indian Railways station codes -> Clean City Names used by Android & AWS Lambda
STATION_TO_CITY = {
    "VZM": "Vizianagaram",
    "VSKP": "Visakhapatnam",
    "BZA": "Vijayawada",
    "GNT": "Guntur",
    "SC": "Hyderabad", "HYB": "Hyderabad", "KCG": "Hyderabad", "LPI": "Hyderabad",
    "MAS": "Chennai", "MS": "Chennai", "TBM": "Chennai", "PER": "Chennai",
    "SBC": "Bengaluru", "YPR": "Bengaluru", "BNC": "Bengaluru", "KJM": "Bengaluru",
    "NDLS": "Delhi", "DLI": "Delhi", "NZM": "Delhi", "ANVT": "Delhi",
    "CSMT": "Mumbai", "LTT": "Mumbai", "DR": "Mumbai", "BDTS": "Mumbai",
    "TPTY": "Tirupati", "RU": "Tirupati",
    "KHT": "Srikalahasti",
    "CTO": "Kanipakam",
    "ANV": "Annavaram",
    "BDCR": "Bhadrachalam",
    "BSB": "Varanasi", "BCY": "Varanasi", "DDU": "Varanasi", "MGS": "Varanasi",
    "AY": "Ayodhya", "FD": "Ayodhya", "AYC": "Ayodhya",
    "MDU": "Madurai",
    "RMM": "Rameswaram",
}

PILGRIMAGE_HUB_CITIES = {
    "Tirupati", "Srikalahasti", "Kanipakam", "Visakhapatnam",
    "Annavaram", "Bhadrachalam", "Varanasi", "Ayodhya", "Madurai", "Rameswaram"
}

# ============================================================
# 1. CURATED TEMPLES (Matches Android + Lambda Schema Exactly)
# ============================================================
TEMPLES = [
    {
        "id": "tirupati",
        "name": "Sri Venkateswara Temple (Tirumala)",
        "city": "Tirupati",
        "state": "Andhra Pradesh",
        "hubStation": "TPTY",
        "lat": 13.6833,
        "lng": 79.3472,
        "darshanTimings": "02:30 AM - 11:30 PM",
        "dressCode": "Traditional Indian Attire (Dhoti / Kurta / Saree)",
        "capacity": 2500,
        "specialDarshanInr": 300,
        "dailySlotsAvailable": 480,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4e/Tirumala_090615.jpg/1200px-Tirumala_090615.jpg",
        "description": "Sacred hilltop shrine of Lord Venkateswara atop Seshachalam Hills, one of the most visited pilgrimage destinations in the world.",
        "crowdForecast": {"Mon": "MODERATE", "Tue": "LOW", "Wed": "LOW", "Thu": "MODERATE", "Fri": "HEAVY", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
    {
        "id": "srikalahasti",
        "name": "Srikalahasteeswara Temple",
        "city": "Srikalahasti",
        "state": "Andhra Pradesh",
        "hubStation": "KHT",
        "lat": 13.7498,
        "lng": 79.6983,
        "darshanTimings": "06:00 AM - 09:00 PM",
        "dressCode": "Modest Traditional Wear",
        "capacity": 1200,
        "specialDarshanInr": 200,
        "dailySlotsAvailable": 340,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/7/70/Srikalahasti_temple.jpg/1200px-Srikalahasti_temple.jpg",
        "description": "Ancient Pancha Bhoota Stalam dedicated to Lord Shiva representing Vayu (Wind), 38 km from Tirupati.",
        "crowdForecast": {"Mon": "MODERATE", "Tue": "LOW", "Wed": "LOW", "Thu": "LOW", "Fri": "MODERATE", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
    {
        "id": "kanipakam",
        "name": "Varasiddhi Vinayaka Temple",
        "city": "Kanipakam",
        "state": "Andhra Pradesh",
        "hubStation": "CTO",
        "lat": 13.2856,
        "lng": 79.0369,
        "darshanTimings": "04:00 AM - 09:30 PM",
        "dressCode": "Traditional Preferred",
        "capacity": 900,
        "specialDarshanInr": 100,
        "dailySlotsAvailable": 290,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c8/Kanipakam_temple_gopuram.jpg/1200px-Kanipakam_temple_gopuram.jpg",
        "description": "Historic Chola-era Swayambhu Ganesha shrine near Chittoor, commonly paired with Tirupati and Srikalahasti.",
        "crowdForecast": {"Mon": "LOW", "Tue": "LOW", "Wed": "LOW", "Thu": "LOW", "Fri": "MODERATE", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
    {
        "id": "simhachalam",
        "name": "Sri Varaha Lakshmi Narasimha Temple",
        "city": "Visakhapatnam",
        "state": "Andhra Pradesh",
        "hubStation": "VSKP",
        "lat": 17.7663,
        "lng": 83.2506,
        "darshanTimings": "07:00 AM - 09:00 PM",
        "dressCode": "Traditional Indian Attire",
        "capacity": 1400,
        "specialDarshanInr": 100,
        "dailySlotsAvailable": 410,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Simhachalam_Temple.jpg/1200px-Simhachalam_Temple.jpg",
        "description": "11th-century Kalinga-architecture hilltop temple overlooking Visakhapatnam dedicated to Lord Narasimha.",
        "crowdForecast": {"Mon": "LOW", "Tue": "LOW", "Wed": "LOW", "Thu": "MODERATE", "Fri": "MODERATE", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
    {
        "id": "annavaram",
        "name": "Sri Veera Venkata Satyanarayana Swamy Temple",
        "city": "Annavaram",
        "state": "Andhra Pradesh",
        "hubStation": "ANV",
        "lat": 17.2827,
        "lng": 82.4044,
        "darshanTimings": "06:00 AM - 09:00 PM",
        "dressCode": "Traditional Preferred",
        "capacity": 1100,
        "specialDarshanInr": 100,
        "dailySlotsAvailable": 360,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/0/03/Annavaram_Temple_View.jpg/1200px-Annavaram_Temple_View.jpg",
        "description": "Serene Ratnagiri hilltop temple on the banks of River Pampa, renowned for Satyanarayana Vratam and prasadam.",
        "crowdForecast": {"Mon": "LOW", "Tue": "LOW", "Wed": "LOW", "Thu": "LOW", "Fri": "MODERATE", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
    {
        "id": "bhadrachalam",
        "name": "Sri Sita Ramachandraswamy Temple",
        "city": "Bhadrachalam",
        "state": "Telangana",
        "hubStation": "BDCR",
        "lat": 17.6688,
        "lng": 80.8936,
        "darshanTimings": "04:30 AM - 09:00 PM",
        "dressCode": "Traditional Indian Attire",
        "capacity": 1300,
        "specialDarshanInr": 150,
        "dailySlotsAvailable": 320,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1c/Bhadrachalam_Temple.jpg/1200px-Bhadrachalam_Temple.jpg",
        "description": "Revered Lord Rama shrine along the Godavari River built by Bhakta Ramadasu in the 17th century.",
        "crowdForecast": {"Mon": "LOW", "Tue": "LOW", "Wed": "LOW", "Thu": "MODERATE", "Fri": "MODERATE", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
    {
        "id": "kashi",
        "name": "Kashi Vishwanath Temple",
        "city": "Varanasi",
        "state": "Uttar Pradesh",
        "hubStation": "BSB",
        "lat": 25.3109,
        "lng": 83.0107,
        "darshanTimings": "03:00 AM - 11:00 PM",
        "dressCode": "Modest Traditional Wear",
        "capacity": 2200,
        "specialDarshanInr": 300,
        "dailySlotsAvailable": 450,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/0/04/Ahilya_Ghat_by_the_Ganges%2C_Varanasi.jpg/1200px-Ahilya_Ghat_by_the_Ganges%2C_Varanasi.jpg",
        "description": "One of the twelve sacred Jyotirlingas on the western bank of the Ganga, linked directly to Lalita Ghat via the Kashi Corridor.",
        "crowdForecast": {"Mon": "HEAVY", "Tue": "MODERATE", "Wed": "LOW", "Thu": "LOW", "Fri": "MODERATE", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
    {
        "id": "ayodhya",
        "name": "Shri Ram Janmabhoomi Mandir",
        "city": "Ayodhya",
        "state": "Uttar Pradesh",
        "hubStation": "AY",
        "lat": 26.7956,
        "lng": 82.1944,
        "darshanTimings": "06:30 AM - 09:30 PM",
        "dressCode": "Modest Attire",
        "capacity": 3000,
        "specialDarshanInr": 0,
        "dailySlotsAvailable": 600,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/d/df/Ayodhya_Ram_Mandir_Inauguration_Day_Picture.jpg/1200px-Ayodhya_Ram_Mandir_Inauguration_Day_Picture.jpg",
        "description": "Grand Nagara-style sandstone temple in Ayodhya dedicated to Ram Lalla, frequently combined with Kashi Vishwanath.",
        "crowdForecast": {"Mon": "MODERATE", "Tue": "HEAVY", "Wed": "LOW", "Thu": "LOW", "Fri": "MODERATE", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
    {
        "id": "madurai",
        "name": "Meenakshi Amman Temple",
        "city": "Madurai",
        "state": "Tamil Nadu",
        "hubStation": "MDU",
        "lat": 9.9195,
        "lng": 78.1193,
        "darshanTimings": "05:00 AM - 09:30 PM",
        "dressCode": "Traditional Indian Attire",
        "capacity": 2000,
        "specialDarshanInr": 100,
        "dailySlotsAvailable": 390,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a2/Madurai_Meenakshi_Amman_Temple.jpg/1200px-Madurai_Meenakshi_Amman_Temple.jpg",
        "description": "Iconic Dravidian temple complex with towering sculpted gopurams dedicated to Goddess Meenakshi and Sundareswarar.",
        "crowdForecast": {"Mon": "LOW", "Tue": "LOW", "Wed": "LOW", "Thu": "MODERATE", "Fri": "HEAVY", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
    {
        "id": "rameswaram",
        "name": "Ramanathaswamy Temple",
        "city": "Rameswaram",
        "state": "Tamil Nadu",
        "hubStation": "RMM",
        "lat": 9.2881,
        "lng": 79.3174,
        "darshanTimings": "05:00 AM - 09:00 PM",
        "dressCode": "Modest Traditional Wear",
        "capacity": 1600,
        "specialDarshanInr": 200,
        "dailySlotsAvailable": 350,
        "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/2/22/Ramanathaswamy_Temple_Corridor.jpg/1200px-Ramanathaswamy_Temple_Corridor.jpg",
        "description": "Sacred Char Dham & Jyotirlinga island temple famous for its 22 holy theerthams and grand pillared corridors.",
        "crowdForecast": {"Mon": "LOW", "Tue": "LOW", "Wed": "LOW", "Thu": "LOW", "Fri": "MODERATE", "Sat": "HEAVY", "Sun": "HEAVY"},
    },
]

# ============================================================
# 2. FLAGSHIP CURATED TRAINS (Guarantees key intermediate routes)
# ============================================================
FLAGSHIP_TRAINS = [
    ("17488", "Tirumala Express", "Visakhapatnam", "VSKP", "Tirupati", "TPTY", "14:00", "05:15", "15h 15m", 755),
    ("17488_VZM", "Tirumala Express (via VZM)", "Vizianagaram", "VZM", "Tirupati", "TPTY", "12:35", "05:15", "16h 40m", 815),
    ("22707", "Visakhapatnam - Tirupati Double Decker", "Visakhapatnam", "VSKP", "Tirupati", "TPTY", "22:25", "11:10", "12h 45m", 755),
    ("12734", "Narayanadri SF Express", "Hyderabad", "SC", "Tirupati", "TPTY", "18:05", "05:55", "11h 50m", 635),
    ("12797", "Venkatadri Express", "Hyderabad", "KCG", "Tirupati", "TPTY", "20:05", "07:20", "11h 15m", 620),
    ("20701", "Secunderabad - Tirupati Vande Bharat", "Hyderabad", "SC", "Tirupati", "TPTY", "06:10", "14:25", "8h 15m", 660),
    ("17250", "Machilipatnam - Tirupati Express", "Vijayawada", "BZA", "Tirupati", "TPTY", "23:10", "06:45", "7h 35m", 390),
    ("16053", "Chennai - Tirupati Express", "Chennai", "MAS", "Tirupati", "TPTY", "14:15", "17:50", "3h 35m", 150),
    ("16204", "Garudadri Express", "Chennai", "MAS", "Tirupati", "TPTY", "16:35", "20:05", "3h 30m", 150),
    ("17209", "Seshadri Express", "Bengaluru", "SBC", "Tirupati", "TPTY", "11:10", "17:45", "6h 35m", 315),
    ("12805", "Janmabhoomi SF Express", "Visakhapatnam", "VSKP", "Annavaram", "ANV", "06:20", "08:05", "1h 45m", 118),
    ("12727", "Godavari SF Express", "Vizianagaram", "VZM", "Visakhapatnam", "VSKP", "15:50", "17:00", "1h 10m", 61),
    ("12728", "Godavari SF Express", "Hyderabad", "SC", "Visakhapatnam", "VSKP", "17:15", "05:15", "12h 00m", 695),
    ("20834", "Secunderabad - Visakhapatnam Vande Bharat", "Hyderabad", "SC", "Visakhapatnam", "VSKP", "15:00", "23:30", "8h 30m", 698),
    ("12862", "Dakshin Link Express", "Hyderabad", "SC", "Annavaram", "ANV", "19:30", "04:55", "9h 25m", 580),
    ("17240", "Simhadri Express", "Visakhapatnam", "VSKP", "Annavaram", "ANV", "07:10", "09:10", "2h 00m", 118),
    ("22436", "New Delhi - Varanasi Vande Bharat", "Delhi", "NDLS", "Varanasi", "BSB", "06:00", "14:00", "8h 00m", 759),
    ("12560", "Shiv Ganga SF Express", "Delhi", "NDLS", "Varanasi", "BSB", "20:05", "06:25", "10h 20m", 759),
    ("22426", "Anand Vihar - Ayodhya Vande Bharat", "Delhi", "ANVT", "Ayodhya", "AY", "06:10", "14:30", "8h 20m", 630),
    ("14206", "Ayodhya Express", "Delhi", "DLI", "Ayodhya", "AY", "18:20", "07:15", "12h 55m", 630),
    ("12791", "Secunderabad - Danapur SF Express", "Hyderabad", "SC", "Varanasi", "BSB", "09:25", "12:10", "26h 45m", 1420),
    ("18523", "Visakhapatnam - Banaras Express", "Visakhapatnam", "VSKP", "Varanasi", "BSB", "04:20", "07:50", "27h 30m", 1360),
    ("18523_VZM", "Visakhapatnam - Banaras Express (via VZM)", "Vizianagaram", "VZM", "Varanasi", "BSB", "05:25", "07:50", "26h 25m", 1300),
    ("12637", "Pandian SF Express", "Chennai", "MS", "Madurai", "MDU", "21:40", "05:15", "7h 35m", 493),
    ("22623", "Chennai - Rameswaram SF Express", "Chennai", "MS", "Rameswaram", "RMM", "19:15", "06:35", "11h 20m", 665),
    ("16734", "Okha - Rameswaram Express (via MDU)", "Madurai", "MDU", "Rameswaram", "RMM", "15:10", "19:15", "4h 05m", 162),
]

# ============================================================
# 3. DOMESTIC FLIGHTS (Realistic INR Pilgrim Corridors)
# ============================================================
FLIGHTS = [
    ("fl_6e_vtz_tir", "IndiGo", "6E-7214", "Visakhapatnam", "VTZ", "Tirupati", "TIR", "08:15", "09:50", 95, 3850, 0),
    ("fl_ix_vtz_tir", "Air India Express", "IX-1742", "Visakhapatnam", "VTZ", "Tirupati", "TIR", "16:40", "18:15", 95, 4120, 0),
    ("fl_6e_hyd_tir", "IndiGo", "6E-7142", "Hyderabad", "HYD", "Tirupati", "TIR", "06:50", "08:05", 75, 3290, 0),
    ("fl_ai_hyd_tir", "Air India", "AI-9521", "Hyderabad", "HYD", "Tirupati", "TIR", "13:10", "14:25", 75, 3950, 0),
    ("fl_6e_blr_tir", "IndiGo", "6E-7189", "Bengaluru", "BLR", "Tirupati", "TIR", "07:35", "08:30", 55, 2950, 0),
    ("fl_6e_del_tir", "IndiGo", "6E-2481", "Delhi", "DEL", "Tirupati", "TIR", "09:15", "11:55", 160, 5690, 0),
    ("fl_6e_hyd_vtz", "IndiGo", "6E-6044", "Hyderabad", "HYD", "Visakhapatnam", "VTZ", "07:20", "08:35", 75, 3450, 0),
    ("fl_qp_blr_vtz", "Akasa Air", "QP-1421", "Bengaluru", "BLR", "Visakhapatnam", "VTZ", "10:15", "11:50", 95, 3990, 0),
    ("fl_6e_del_vns", "IndiGo", "6E-2211", "Delhi", "DEL", "Varanasi", "VNS", "07:10", "08:35", 85, 3690, 0),
    ("fl_qp_del_vns", "Akasa Air", "QP-1522", "Delhi", "DEL", "Varanasi", "VNS", "15:20", "16:45", 85, 3490, 0),
    ("fl_ix_del_ayj", "Air India Express", "IX-2789", "Delhi", "DEL", "Ayodhya", "AYJ", "08:30", "09:50", 80, 3550, 0),
    ("fl_6e_del_ayj", "IndiGo", "6E-2128", "Delhi", "DEL", "Ayodhya", "AYJ", "11:55", "13:15", 80, 3890, 0),
    ("fl_6e_hyd_vns", "IndiGo", "6E-6312", "Hyderabad", "HYD", "Varanasi", "VNS", "06:40", "08:40", 120, 4650, 0),
    ("fl_6e_bom_vns", "IndiGo", "6E-5082", "Mumbai", "BOM", "Varanasi", "VNS", "09:45", "12:05", 140, 4950, 0),
    ("fl_6e_maa_ixm", "IndiGo", "6E-7251", "Chennai", "MAA", "Madurai", "IXM", "07:45", "09:00", 75, 3150, 0),
    ("fl_6e_hyd_ixm", "IndiGo", "6E-7195", "Hyderabad", "HYD", "Madurai", "IXM", "10:30", "12:25", 115, 4290, 0),
]

# ============================================================
# 4. BUS CORRIDORS (Generates 3 Realistic Tiers Per Corridor)
# ============================================================
BUS_CORRIDORS = [
    ("Vizianagaram", "Tirupati", 810, 15.5, "APSRTC"),
    ("Visakhapatnam", "Tirupati", 755, 14.0, "APSRTC"),
    ("Vijayawada", "Tirupati", 385, 7.5, "APSRTC"),
    ("Hyderabad", "Tirupati", 560, 10.5, "TSRTC"),
    ("Chennai", "Tirupati", 135, 3.5, "APSRTC"),
    ("Bengaluru", "Tirupati", 250, 5.5, "APSRTC"),
    ("Visakhapatnam", "Annavaram", 125, 2.8, "APSRTC"),
    ("Vizianagaram", "Visakhapatnam", 62, 1.5, "APSRTC"),
    ("Hyderabad", "Visakhapatnam", 620, 11.5, "APSRTC"),
    ("Hyderabad", "Bhadrachalam", 315, 6.8, "TSRTC"),
    ("Visakhapatnam", "Bhadrachalam", 285, 6.5, "APSRTC"),
    ("Delhi", "Varanasi", 820, 13.5, "UPSRTC"),
    ("Delhi", "Ayodhya", 685, 11.0, "UPSRTC"),
    ("Varanasi", "Ayodhya", 215, 4.5, "UPSRTC"),
    ("Chennai", "Madurai", 460, 8.0, "TNSTC"),
    ("Madurai", "Rameswaram", 172, 3.5, "TNSTC"),
]


# ============================================================
# HELPER FUNCTIONS
# ============================================================
def haversine_m(lat1, lon1, lat2, lon2):
    r = 6371000
    p1, p2 = math.radians(lat1), math.radians(lat2)
    dp, dl = math.radians(lat2 - lat1), math.radians(lon2 - lon1)
    a = math.sin(dp / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(dl / 2) ** 2
    return int(r * 2 * math.asin(math.sqrt(a)))


def calc_train_fares(distance_km: float):
    km = max(120, float(distance_km or 450))
    return {
        "SL": max(145, int(round((km * 0.62) / 5) * 5)),
        "3A": max(495, int(round((km * 1.68) / 5) * 5)),
        "2A": max(710, int(round((km * 2.42) / 5) * 5)),
    }


def fetch_github_trains():
    """
    Downloads real Indian Railways trains.json from GitHub (datameet/railways)
    and extracts authentic routes touching our pilgrimage hubs.
    """
    trains_map = {}

    # 1. Start with curated flagship trains so every primary demo route is guaranteed
    for row in FLAGSHIP_TRAINS:
        t_no, name, f_city, f_code, t_city, t_code, dep, arr, dur, km = row
        doc_id = f"tr_{t_no.lower()}"
        trains_map[doc_id] = {
            "id": doc_id,
            "trainNo": t_no.split("_")[0],
            "name": name,
            "fromCity": f_city,
            "fromCode": f_code,
            "toCity": t_city,
            "toCode": t_code,
            "depTime": dep,
            "arrTime": arr,
            "duration": dur,
            "runDays": ["Daily"],
            "fares": calc_train_fares(km),
            "seatsLeft": {"SL": random.randint(24, 90), "3A": random.randint(10, 42), "2A": random.randint(4, 18)},
        }

    # 2. Fetch live open dataset from GitHub (datameet/railways)
    print(f"[1/4] Downloading real Indian Railways dataset from GitHub ({DATAMEET_TRAINS_URL})...")
    try:
        resp = requests.get(DATAMEET_TRAINS_URL, timeout=45)
        resp.raise_for_status()
        geojson = resp.json()
        features = geojson.get("features", [])
        added = 0

        for feat in features:
            props = feat.get("properties") or {}
            f_code = (props.get("from_station_code") or "").strip().upper()
            t_code = (props.get("to_station_code") or "").strip().upper()

            if f_code not in STATION_TO_CITY or t_code not in STATION_TO_CITY:
                continue

            f_city = STATION_TO_CITY[f_code]
            t_city = STATION_TO_CITY[t_code]
            if f_city == t_city:
                continue

            # Keep trains where either origin or destination is one of our pilgrimage hubs
            if f_city not in PILGRIMAGE_HUB_CITIES and t_city not in PILGRIMAGE_HUB_CITIES:
                continue

            t_no = str(props.get("number") or "").strip()
            t_name = str(props.get("name") or "").strip()
            if not t_no or not t_name:
                continue

            doc_id = f"tr_gh_{t_no}_{f_code}_{t_code}".lower()
            if f"tr_{t_no.lower()}" in trains_map or doc_id in trains_map:
                continue

            dep = str(props.get("departure") or "18:00")[:5]
            arr = str(props.get("arrival") or "06:00")[:5]
            dur_h = props.get("duration_h") or 8
            dur_m = props.get("duration_m") or 0
            dist_km = props.get("distance") or 450

            trains_map[doc_id] = {
                "id": doc_id,
                "trainNo": t_no,
                "name": t_name,
                "fromCity": f_city,
                "fromCode": f_code,
                "toCity": t_city,
                "toCode": t_code,
                "depTime": dep,
                "arrTime": arr,
                "duration": f"{int(dur_h)}h {int(dur_m):02d}m",
                "runDays": ["Daily"],
                "fares": calc_train_fares(dist_km),
                "seatsLeft": {"SL": random.randint(18, 85), "3A": random.randint(8, 38), "2A": random.randint(4, 16)},
            }
            added += 1
            if added >= 95:  # Cap cleanly to stay fast & well inside Spark free tier
                break

        print(f"      -> Loaded {added} real trains from GitHub + {len(FLAGSHIP_TRAINS)} flagship trains.")
    except Exception as e:
        print(f"      -> GitHub download skipped ({e}). Using {len(FLAGSHIP_TRAINS)} flagship trains.")

    return list(trains_map.values())


def fetch_osm_stays():
    """
    Fetches REAL nearby hotels & guest houses around every temple via OpenStreetMap Overpass API
    and pairs each temple with a curated budget Trust Dharamshala.
    """
    print("[2/4] Fetching real nearby hotels around each temple from OpenStreetMap Overpass...")
    all_stays = []

    for temple in TEMPLES:
        tid = temple["id"]
        city = temple["city"]

        # Always seed 1 authentic low-cost Temple Trust Dharamshala close to the gate
        all_stays.append({
            "id": f"stay_dharamshala_{tid}",
            "templeId": tid,
            "city": city,
            "name": f"{city} Temple Trust Dharamshala",
            "category": "DHARAMSHALA",
            "distanceToTempleM": 240,
            "pricePerNight": 450 if tid != "tirupati" else 550,
            "pureVeg": True,
            "seniorFriendly": True,
            "rating": 4.4,
            "roomsAvailable": 28,
        })

        query = f"""
        [out:json][timeout:18];
        (
          node["tourism"~"hotel|guest_house|hostel"](around:4500,{temple['lat']},{temple['lng']});
          way["tourism"~"hotel|guest_house|hostel"](around:4500,{temple['lat']},{temple['lng']});
        );
        out center 7;
        """

        found_count = 0
        for endpoint in OVERPASS_ENDPOINTS:
            try:
                resp = requests.post(endpoint, data={"data": query}, timeout=22)
                if resp.status_code != 200:
                    continue
                elements = resp.json().get("elements", [])
                seen_names = set()
                for idx, el in enumerate(elements):
                    tags = el.get("tags") or {}
                    name = (tags.get("name") or "").strip()
                    if not name or name.lower() in seen_names:
                        continue
                    seen_names.add(name.lower())

                    lat = el.get("lat") or (el.get("center") or {}).get("lat", temple["lat"])
                    lng = el.get("lon") or (el.get("center") or {}).get("lon", temple["lng"])
                    dist_m = max(120, haversine_m(temple["lat"], temple["lng"], lat, lng))
                    tourism = tags.get("tourism", "hotel")
                    is_gh = tourism in ("guest_house", "hostel")

                    all_stays.append({
                        "id": f"stay_osm_{tid}_{idx}",
                        "templeId": tid,
                        "city": city,
                        "name": name,
                        "category": "DHARAMSHALA" if is_gh else "BUDGET_HOTEL",
                        "distanceToTempleM": dist_m,
                        "pricePerNight": random.choice([750, 850, 950]) if is_gh else random.choice([1250, 1450, 1750, 2100]),
                        "pureVeg": True,
                        "seniorFriendly": dist_m <= 900,
                        "rating": round(random.uniform(4.0, 4.7), 1),
                        "roomsAvailable": random.randint(6, 22),
                    })
                    found_count += 1
                    if found_count >= 5:
                        break
                break  # Succeeded on this Overpass mirror
            except Exception:
                continue

        # Fallback clean budget hotel if Overpass mirror timed out for a small town
        if found_count == 0:
            all_stays.append({
                "id": f"stay_hotel_{tid}_1",
                "templeId": tid,
                "city": city,
                "name": f"Sri Lakshmi Residency, {city}",
                "category": "BUDGET_HOTEL",
                "distanceToTempleM": 550,
                "pricePerNight": 1350,
                "pureVeg": True,
                "seniorFriendly": True,
                "rating": 4.2,
                "roomsAvailable": 14,
            })

        print(f"      -> {city}: 1 Trust Dharamshala + {max(found_count, 1)} nearby hotel(s)")
        time.sleep(0.8)  # Be polite to public Overpass mirrors

    return all_stays


def build_buses():
    buses = []
    for idx, (f_city, t_city, km, hrs, state_op) in enumerate(BUS_CORRIDORS):
        slug = f"{f_city[:3]}_{t_city[:3]}".lower()
        buses.extend([
            {
                "id": f"bus_{slug}_{idx}_sl",
                "operator": f"{state_op} Super Luxury",
                "busType": "Non-AC Pushback (2+2)",
                "fromCity": f_city,
                "toCity": t_city,
                "depTime": "20:15",
                "arrTime": "06:30" if hrs > 6 else "23:45",
                "durationHrs": hrs,
                "fare": max(140, int(round((km * 1.25) / 10) * 10)),
                "seatsLeft": random.randint(14, 34),
            },
            {
                "id": f"bus_{slug}_{idx}_ac",
                "operator": f"{state_op} Garuda / AC Volvo",
                "busType": "AC Multi-Axle Seater",
                "fromCity": f_city,
                "toCity": t_city,
                "depTime": "21:30",
                "arrTime": "07:15" if hrs > 6 else "00:30",
                "durationHrs": round(max(1.2, hrs - 0.5), 1),
                "fare": max(260, int(round((km * 2.05) / 10) * 10)),
                "seatsLeft": random.randint(10, 26),
            },
            {
                "id": f"bus_{slug}_{idx}_priv",
                "operator": "Orange / Morning Star Travels",
                "busType": "AC Sleeper (2+1)",
                "fromCity": f_city,
                "toCity": t_city,
                "depTime": "22:00",
                "arrTime": "07:45" if hrs > 6 else "01:00",
                "durationHrs": round(max(1.2, hrs - 0.5), 1),
                "fare": max(340, int(round((km * 2.45) / 10) * 10)),
                "seatsLeft": random.randint(6, 18),
            },
        ])
    return buses


def build_flights():
    return [
        {
            "id": fid,
            "airline": airline,
            "flightNo": fno,
            "fromCity": f_city,
            "fromIata": f_iata,
            "toCity": t_city,
            "toIata": t_iata,
            "depTime": dep,
            "arrTime": arr,
            "durationMins": mins,
            "fare": fare,
            "stops": stops,
        }
        for (fid, airline, fno, f_city, f_iata, t_city, t_iata, dep, arr, mins, fare, stops) in FLIGHTS
    ]


def build_live_crowd():
    """Creates realistic initial live crowd docs in Firestore `live_crowd/{templeId}`."""
    now_ts = int(time.time())
    presets = {
        "tirupati": (2150, 520, 1630, 68, "MODERATE"),
        "srikalahasti": (490, 210, 280, 18, "LOW"),
        "kanipakam": (340, 160, 180, 12, "LOW"),
        "simhachalam": (760, 310, 450, 24, "LOW"),
        "annavaram": (610, 290, 320, 20, "LOW"),
        "bhadrachalam": (520, 200, 320, 22, "LOW"),
        "kashi": (2680, 740, 1940, 95, "HEAVY"),
        "ayodhya": (2400, 820, 1580, 55, "MODERATE"),
        "madurai": (980, 410, 570, 26, "LOW"),
        "rameswaram": (710, 280, 430, 22, "LOW"),
    }
    docs = []
    for t in TEMPLES:
        tid = t["id"]
        inc, outc, net, wait, status = presets.get(tid, (500, 200, 300, 20, "LOW"))
        docs.append({
            "id": tid,
            "in_count": inc,
            "out_count": outc,
            "net_inside": net,
            "capacity": t["capacity"],
            "wait_mins": wait,
            "status": status,
            "updated_at": now_ts,
        })
    return docs


def batch_upload(db_client, collection_name: str, docs: list):
    batch = db_client.batch()
    count = 0
    for doc in docs:
        doc_id = str(doc["id"])
        ref = db_client.collection(collection_name).document(doc_id)
        batch.set(ref, doc)
        count += 1
        if count % 400 == 0:
            batch.commit()
            batch = db_client.batch()
    if count % 400 != 0:
        batch.commit()
    print(f"      -> Uploaded {count:3d} docs -> Firestore/{collection_name}")
    return count


# ============================================================
# MAIN EXECUTION
# ============================================================
def main():
    print("=== YatraSetu Cloud Firestore Data Seeder ===")
    cred = credentials.Certificate(SERVICE_ACCOUNT_FILE)
    firebase_admin.initialize_app(cred)
    db_client = firestore.client()

    trains = fetch_github_trains()
    stays = fetch_osm_stays()
    buses = build_buses()
    flights = build_flights()
    live_crowd = build_live_crowd()
    cab_config = [{
        "id": "cab_pricing",
        "hatchbackPerKm": 13,
        "sedanPerKm": 16,
        "innovaPerKm": 22,
        "shortDriverAllowance": 150,
        "longDriverAllowance": 300,
    }]

    print("[3/4] Uploading all collections to Cloud Firestore...")
    total_writes = 0
    total_writes += batch_upload(db_client, "temples", TEMPLES)
    total_writes += batch_upload(db_client, "trains", trains)
    total_writes += batch_upload(db_client, "buses", buses)
    total_writes += batch_upload(db_client, "flights", flights)
    total_writes += batch_upload(db_client, "stays", stays)
    total_writes += batch_upload(db_client, "config", cab_config)
    total_writes += batch_upload(db_client, "live_crowd", live_crowd)

    print(f"[4/4] DONE! {total_writes} total documents seeded cleanly into Cloud Firestore.")
    print("      Your Android App, AWS Lambda Optimizer, Admin Console, and Camera now share live data!")


if __name__ == "__main__":
    main()