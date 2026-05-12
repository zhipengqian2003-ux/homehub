const express = require('express');
const cors = require('cors');
const path = require('path');
const config = require('./config');
const auth = require('./middleware/auth');

const app = express();

app.use(cors());
app.use(express.json());

app.use('/api/user', require('./routes/user'));

app.use('/api/restaurants', auth, require('./routes/restaurants'));
app.use('/api/dishes', auth, require('./routes/dishes'));
app.use('/api/lottery', auth, require('./routes/lottery'));

app.use(express.static(path.join(__dirname, '../client/dist')));

app.get('*', (req, res) => {
  res.sendFile(path.join(__dirname, '../client/dist/index.html'));
});

app.listen(config.server.port, () => {
  console.log(`服务器运行在 http://localhost:${config.server.port}`);
});
