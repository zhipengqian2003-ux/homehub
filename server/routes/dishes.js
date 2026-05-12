const express = require('express');
const router = express.Router();
const dishController = require('../controller/dishController');

router.get('/enabled', (req, res) => dishController.getEnabled(req, res));
router.get('/:restaurantId', (req, res) => dishController.getByRestaurantId(req, res));
router.post('/', (req, res) => dishController.create(req, res));
router.put('/:id/toggle', (req, res) => dishController.toggleEnabled(req, res));
router.delete('/:id', (req, res) => dishController.delete(req, res));

module.exports = router;
