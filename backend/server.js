const express = require('express');
const cors = require('cors');
require('dotenv').config();

const app = express();
const port = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// Routes
app.use('/trends', require('./routes/trends'));
app.use('/skills', require('./routes/skills'));
app.use('/enhance', require('./routes/enhance'));
app.use('/connections-suggestions', require('./routes/connections'));
app.use('/drafts', require('./routes/drafts'));

app.listen(port, () => {
  console.log(`Server is running on port ${port}`);
});
