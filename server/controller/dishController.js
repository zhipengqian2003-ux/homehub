const dishService = require('../service/dishService');

class DishController {
  async getByRestaurantId(req, res) {
    try {
      const list = await dishService.getByRestaurantId(req.params.restaurantId);
      res.json(list);
    } catch (e) {
      res.status(500).json({ error: e.message });
    }
  }

  async getEnabled(req, res) {
    try {
      const restaurantId = req.query.restaurantId || null;
      const list = await dishService.getEnabled(req.userId, restaurantId);
      res.json(list);
    } catch (e) {
      res.status(500).json({ error: e.message });
    }
  }

  async create(req, res) {
    try {
      const { restaurant_id, name, price } = req.body;
      const result = await dishService.create(restaurant_id, name, price);
      res.json(result);
    } catch (e) {
      res.status(400).json({ error: e.message });
    }
  }

  async toggleEnabled(req, res) {
    try {
      await dishService.toggleEnabled(req.params.id, req.body.enabled);
      res.json({ success: true });
    } catch (e) {
      res.status(500).json({ error: e.message });
    }
  }

  async delete(req, res) {
    try {
      await dishService.delete(req.params.id);
      res.json({ success: true });
    } catch (e) {
      res.status(500).json({ error: e.message });
    }
  }
}

module.exports = new DishController();
