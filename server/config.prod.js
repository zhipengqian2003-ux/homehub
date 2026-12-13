module.exports = {
  port: 3000,

  db: {
    host: process.env.DB_HOST || "localhost",
    port: 3306,
    user: "root",
    password: "@Qzp20030704",
    database: "dinner",
  },

  jwt: {
    secret: "dinner-prod-secret-key-2026-secure",
    expiresIn: "3650d",
  },
};
