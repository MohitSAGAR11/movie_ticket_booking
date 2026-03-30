package service;

import enums.SeatType;
import model.Show;

public class PricingEngine {
    public double calcPrice(Show show, SeatType type) {
        double multiplier = (type == SeatType.RECLINER) ? 2.0 : 1.0;
        return show.getBasePrice() * show.getDemandFactor() * multiplier;
    }
}
