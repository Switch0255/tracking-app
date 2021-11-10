const firebase = require("firebase");
const firebaseConfig = {
    apiKey: "AIzaSyAooconaGrvCB960l8ZuxwvBuqG4I5x-DI",
    authDomain: "indi-tutorial.firebaseapp.com",
    projectId: "indi-tutorial",
    storageBucket: "indi-tutorial.appspot.com",
    messagingSenderId: "344079106121",
    appId: "1:344079106121:web:f76bc895553d82044e7f98",
    measurementId: "G-QVCHD13Y4W"
};

firebase.initializeApp(firebaseConfig);
const db = firebase.firestore();
const collection = db.collection("Users");

module.exports = collection;