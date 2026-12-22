package edu.sst.campusequipmentlending.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

final class Tags {

    private Tags() {}

    static Set<String> normalize(List<String> tags) {
        Set<String> result = new TreeSet<>();

        for (String tag : tags) {
            result.add(tag.trim().toLowerCase(Locale.ROOT));
        }

        return result;
    }

    static List<String> toList(Set<String> tags) {
        return tags.stream().sorted().toList();
    }
}