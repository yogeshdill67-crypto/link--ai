const express = require('express');
const router = express.Router();
const { GoogleGenAI } = require('@google/genai');

router.post('/', async (req, res) => {
    try {
        const { topic, rawContent, tone = 'professional' } = req.body;
        
        if (!topic || !rawContent) {
            return res.status(400).json({ error: 'Topic and rawContent are required' });
        }

        if (!process.env.GEMINI_API_KEY || process.env.GEMINI_API_KEY === 'your_gemini_api_key_here') {
            return res.status(500).json({ error: 'GEMINI_API_KEY is not configured in .env' });
        }

        const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY });
        const prompt = `You are helping write a LinkedIn post based on this trend/news item.

Topic: ${topic}
Source summary: ${rawContent}
Tone: ${tone}

Write a LinkedIn post that:
- Opens with a strong 1-line hook
- Gives 2-3 concise insight bullets
- Ends with a short question or call-to-action to invite engagement
- Stays under 1300 characters
- Sounds natural, not overly salesy or generic

Return only the post text, nothing else.`;

        const response = await ai.models.generateContent({
            model: 'gemini-2.5-flash',
            contents: prompt,
        });

        res.json({ enhancedPost: response.text });
    } catch (error) {
        console.error("Enhance error:", error);
        res.status(500).json({ error: 'Failed to enhance post' });
    }
});

module.exports = router;
