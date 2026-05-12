module.exports = {
  server: {
    port: 3000
  },

  database: {
    host: 'localhost',
    port: 3306,
    user: 'root',
    password: '888888',
    database: 'dinner'
  },

  jwt: {
    secret: 'dinner-lottery-secret-key-2026',
    expiresIn: '365d'
  }
};
