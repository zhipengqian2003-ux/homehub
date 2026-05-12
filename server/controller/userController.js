const userService = require('../service/userService');

class UserController {
  async register(req, res) {
    try {
      const { username, password } = req.body;
      const result = await userService.register(username, password);
      res.json(result);
    } catch (e) {
      res.status(400).json({ error: e.message });
    }
  }

  async login(req, res) {
    try {
      const { username, password } = req.body;
      const result = await userService.login(username, password);
      res.json(result);
    } catch (e) {
      res.status(400).json({ error: e.message });
    }
  }
}

module.exports = new UserController();
