module.exports = {
  port: 3000,

  db: {
    host: 'localhost',
    port: 3306,
    user: 'root',
    password: '888888',
    database: 'dinner'
  },

  jwt: {
    secret: 'dinner-prod-secret-key-2026-secure',
    expiresIn: '365d'
  }
};
