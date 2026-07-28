const express = require('express');
const router = express.Router();

router.get('/', (req, res) => {
    // Stubbed response for now to unblock frontend
    res.json([
        { name: "Tech Hiring Insights", reason: "Posts frequently about IoT hiring trends" },
        { name: "Embedded Innovators", reason: "Shares domain knowledge in your field" }
    ]);
});

module.exports = router;
