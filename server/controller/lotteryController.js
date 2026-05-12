const lotteryService = require('../service/lotteryService');

class LotteryController {
  async pickRestaurant(req, res) {
    try {
      const result = await lotteryService.pickRestaurant(req.userId);
      res.json(result);
    } catch (e) {
      res.status(404).json({ error: e.message });
    }
  }

  async pickDish(req, res) {
    try {
      const result = await lotteryService.pickDish(req.userId, req.query.restaurantId);
      res.json(result);
    } catch (e) {
      res.status(404).json({ error: e.message });
    }
  }
}

module.exports = new LotteryController();
