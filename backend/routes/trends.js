const express = require('express');
const router = express.Router();
const axios = require('axios');
const Parser = require('rss-parser');

const parser = new Parser();

// Simple in-memory cache
let trendsCache = null;
let lastFetchTime = 0;
const CACHE_TTL = 30 * 60 * 1000; // 30 minutes

router.get('/', async (req, res) => {
    try {
        const now = Date.now();
        if (trendsCache && (now - lastFetchTime < CACHE_TTL)) {
            return res.json(trendsCache);
        }

        const results = [];

        // 1. Fetch Dev.to APIs
        try {
            const devToResponse = await axios.get('https://dev.to/api/articles?per_page=5');
            const devToData = devToResponse.data.map(item => ({
                source: 'dev.to',
                title: item.title,
                summary: item.description,
                url: item.url,
                publishedAt: item.published_at
            }));
            results.push(...devToData);
        } catch (e) {
            console.error("Error fetching dev.to:", e.message);
        }

        // 2. Fetch Hacker News (top 5 stories)
        try {
            const hnTop = await axios.get('https://hacker-news.firebaseio.com/v0/topstories.json');
            const top5Ids = hnTop.data.slice(0, 5);
            
            const hnPromises = top5Ids.map(id => axios.get(`https://hacker-news.firebaseio.com/v0/item/${id}.json`));
            const hnResponses = await Promise.all(hnPromises);
            
            const hnData = hnResponses.map(response => {
                const item = response.data;
                return {
                    source: 'Hacker News',
                    title: item.title,
                    summary: `Score: ${item.score}, by: ${item.by}`, 
                    url: item.url || `https://news.ycombinator.com/item?id=${item.id}`,
                    publishedAt: new Date(item.time * 1000).toISOString()
                };
            });
            results.push(...hnData);
        } catch (e) {
            console.error("Error fetching Hacker News:", e.message);
        }

        results.sort((a, b) => new Date(b.publishedAt) - new Date(a.publishedAt));

        trendsCache = results;
        lastFetchTime = now;

        res.json(results);
    } catch (error) {
        console.error("Trends error:", error);
        res.status(500).json({ error: 'Failed to fetch trends' });
    }
});

module.exports = router;
