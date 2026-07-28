const express = require('express');
const router = express.Router();

router.get('/', (req, res) => {
    // Stubbed response for now to unblock frontend
    res.json([
        { skill: "Embedded Systems", mentionCount: 142 },
        { skill: "IoT", mentionCount: 128 },
        { skill: "C++", mentionCount: 95 },
        { skill: "Python", mentionCount: 88 },
        { skill: "RTOS", mentionCount: 76 }
    ]);
});

module.exports = router;
