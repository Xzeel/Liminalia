/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.config;

public final class LiminaliaConfig {
    public GeneralSettings general = new GeneralSettings();
    public TitleSettings biomeTitle = TitleSettings.biomeDefaults();
    public DimensionTitleSettings dimensionTitle = DimensionTitleSettings.defaults();
    public DiscoverySettings discovery = new DiscoverySettings();
    public SuppressionSettings smartSuppression = new SuppressionSettings();
    public BlacklistSettings blacklist = new BlacklistSettings();

    public static LiminaliaConfig defaults() {
        return new LiminaliaConfig();
    }

    public void sanitize() {
        general.sanitize();
        biomeTitle.sanitize(TitleSettings.biomeDefaults());
        dimensionTitle.sanitize(DimensionTitleSettings.defaults());
        discovery.sanitize();
        smartSuppression.sanitize();
        blacklist.sanitize();
    }
}
