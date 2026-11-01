package ilp.ilp_submission_2.integration;

import ilp.ilp_submission_2.model.RestrictedArea;

public final class EditorAreaAdapter {
    private EditorAreaAdapter() {}
    public static RestrictedArea convert(EditorAreasResponse.Area area) {
        if (area == null) throw new AreaSourceException("Null editor area");
        var limits = area.limits();
        if ("no-fly".equals(area.type())) {
            if (limits == null || !Integer.valueOf(0).equals(limits.getLower()) ||
                    !Integer.valueOf(-1).equals(limits.getUpper()))
                throw new AreaSourceException("No-fly type requires limits 0/-1");
        } else if ("restricted".equals(area.type())) {
            if (limits == null || limits.getLower() == null || limits.getUpper() == null ||
                    limits.getLower() < 0 || limits.getUpper() <= limits.getLower())
                throw new AreaSourceException("Restricted type requires bounded altitude limits");
        } else throw new AreaSourceException("Unknown editor area type");
        return AreaNormalizer.normalize(new RestrictedArea(area.id(), area.name(), limits, area.vertices()));
    }
}
