const express = require('express');
const router = express.Router();
const { db } = require('../firebaseConfig');
const { collection, addDoc, getDocs, query, orderBy } = require('firebase/firestore');

router.post('/', async (req, res) => {
    try {
        const { topic, originalSummary, enhancedPost } = req.body;
        
        if (!topic || !enhancedPost) {
            return res.status(400).json({ error: 'Topic and enhancedPost are required' });
        }

        const docRef = await addDoc(collection(db, "drafts"), {
            topic,
            originalSummary: originalSummary || "",
            enhancedPost,
            createdAt: new Date().toISOString()
        });

        res.json({ id: docRef.id, message: "Draft saved successfully" });
    } catch (error) {
        console.error("Error saving draft:", error);
        res.status(500).json({ error: 'Failed to save draft' });
    }
});

router.get('/', async (req, res) => {
    try {
        const draftsRef = collection(db, "drafts");
        const q = query(draftsRef, orderBy("createdAt", "desc"));
        const querySnapshot = await getDocs(q);
        
        const drafts = [];
        querySnapshot.forEach((doc) => {
            drafts.push({ id: doc.id, ...doc.data() });
        });

        res.json(drafts);
    } catch (error) {
        console.error("Error fetching drafts:", error);
        res.status(500).json({ error: 'Failed to fetch drafts' });
    }
});

module.exports = router;
