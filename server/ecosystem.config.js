module.exports = {
  apps: [
    {
      name: "dinner-server",
      script: "app.js",
      instances: 1,
      autorestart: true,
      watch: false,
      max_memory_restart: "200M",
      env: {
        //不加任何env会选择这个环境
        NODE_ENV: "production",
      },
    },
  ],
};
