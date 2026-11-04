module.exports = {
  port: 3000,

  db: {
    host: process.env.DB_HOST || "localhost",
    // host: 'localhost',
    port: 3306,
    user: "root",
    password: "@Qzp20030704",
    database: "dinner",
  },

  jwt: {
    secret: "dinner-dev-secret-key-2026",
    expiresIn: "365d",
  },
};
