const env = process.env.NODE_ENV || 'development';
const config = require(`./config.${env === 'production' ? 'prod' : 'dev'}.js`);

module.exports = config;
