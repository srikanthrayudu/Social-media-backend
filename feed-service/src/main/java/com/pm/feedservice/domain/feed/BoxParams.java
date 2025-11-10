package com.pm.feedservice.domain.feed;

/**
 * Box-specific parameters (weights) used by the ML ranking service
 * and by the local fallback scoring formula.
 */
public class BoxParams {
    private double wViews;
    private double wLikes;
    private double wWatchTime;
    private double wShares;

    public BoxParams() {}

    public BoxParams(double wViews, double wLikes, double wWatchTime, double wShares) {
        this.wViews = wViews;
        this.wLikes = wLikes;
        this.wWatchTime = wWatchTime;
        this.wShares = wShares;
    }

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

    public double getWViews() {
        return wViews;
    }

    public void setWViews(double wViews) {
        this.wViews = wViews;
    }

    public double getWLikes() {
        return wLikes;
    }

    public void setWLikes(double wLikes) {
        this.wLikes = wLikes;
    }

    public double getWWatchTime() {
        return wWatchTime;
    }

    public void setWWatchTime(double wWatchTime) {
        this.wWatchTime = wWatchTime;
    }

    public double getWShares() {
        return wShares;
    }

    public void setWShares(double wShares) {
        this.wShares = wShares;
    }
}

