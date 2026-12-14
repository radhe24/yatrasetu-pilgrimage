import { initializeApp } from "firebase/app";
import { getFirestore } from "firebase/firestore";
import { getAnalytics, isSupported as isAnalyticsSupported } from "firebase/analytics";

const firebaseConfig = {
  apiKey: "AIzaSyB-0G3EC8U2LiTUthDdVA6RvPogHrjFNgs",
  authDomain: "piligrimage-b1e49.firebaseapp.com",
  projectId: "piligrimage-b1e49",
  storageBucket: "piligrimage-b1e49.firebasestorage.app",
  messagingSenderId: "308082982105",
  appId: "1:308082982105:web:31b44be615a7c3661652c8",
  measurementId: "G-Y7Y3EV5ECF"
};

export const firebaseApp = initializeApp(firebaseConfig);
export const db = getFirestore(firebaseApp);

// Safely initialize Analytics only in environments where browser cookies/HTTP are supported
export let analytics = null;
isAnalyticsSupported()
  .then((supported) => {
    if (supported && typeof window !== "undefined" && window.location.protocol !== "file:") {
      analytics = getAnalytics(firebaseApp);
    }
  })
  .catch(() => {
    analytics = null;
  });
