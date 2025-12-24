package com.pm.feedservice.domain.feed;

/**
 * Box-specific parameters (weights) used by the ML ranking service
 * and by the local fallback scoring formula.
 */
public record BoxParams(double wViews, double wLikes, double wWatchTime, double wShares) {

    public static BoxParamsBuilder builder() {
        return new BoxParamsBuilder();
    }

    public static class BoxParamsBuilder {
        private double wViews;
        private double wLikes;
        private double wWatchTime;
        private double wShares;

        public BoxParamsBuilder wViews(double wViews) {
            this.wViews = wViews;
            return this;
        }

        public BoxParamsBuilder wLikes(double wLikes) {
            this.wLikes = wLikes;
            return this;
        }

        public BoxParamsBuilder wWatchTime(double wWatchTime) {
            this.wWatchTime = wWatchTime;
            return this;
        }

        public BoxParamsBuilder wShares(double wShares) {
            this.wShares = wShares;
            return this;
        }

        public BoxParams build() {
            return new BoxParams(wViews, wLikes, wWatchTime, wShares);
        }
    }

    // Getters for compatibility
    public double getWViews() {
        return wViews();
    }

    public double getWLikes() {
        return wLikes();
    }

    public double getWWatchTime() {
        return wWatchTime();
    }

    public double getWShares() {
        return wShares();
    }
}
