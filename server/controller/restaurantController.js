const restaurantService = require('../service/restaurantService');

class RestaurantController {
  async getAll(req, res) {
    try {
      const list = await restaurantService.getAll(req.userId);
      res.json(list);
    } catch (e) {
      res.status(500).json({ error: e.message });
    }
  }

  async create(req, res) {
    try {
      const result = await restaurantService.create(req.userId, req.body.name);
      res.json(result);
    } catch (e) {
      res.status(400).json({ error: e.message });
    }
  }

  async update(req, res) {
    try {
      const result = await restaurantService.update(req.params.id, req.body.name);
      res.json(result);
    } catch (e) {
      res.status(400).json({ error: e.message });
    }
  }

  async toggleEnabled(req, res) {
    try {
      await restaurantService.toggleEnabled(req.params.id, req.body.enabled);
      res.json({ success: true });
    } catch (e) {
      res.status(500).json({ error: e.message });
    }
  }

  async delete(req, res) {
    try {
      await restaurantService.delete(req.params.id);
      res.json({ success: true });
    } catch (e) {
      res.status(500).json({ error: e.message });
    }
  }
}

module.exports = new RestaurantController();
