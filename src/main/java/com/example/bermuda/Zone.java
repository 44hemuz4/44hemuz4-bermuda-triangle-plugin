package com.example.bermuda;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Zone {

    private final List<double[]> vertices;

    private Zone(List<double[]> vertices) {
        this.vertices = vertices;
    }

    public static Zone fromConfig(FileConfiguration cfg) {
        List<double[]> vs = new ArrayList<>();
        List<?> list = cfg.getMapList("zone.vertices");
        for (Object o : list) {
            if (o instanceof List<?> pair && pair.size() >= 2
                    && pair.get(0) instanceof Number nx && pair.get(1) instanceof Number nz) {
                vs.add(new double[]{nx.doubleValue(), nz.doubleValue()});
            }
        }
        return new Zone(vs);
    }

    /** Классическая проверка точки в полигоне (ray casting). */
    public boolean contains(double x, double z) {
        int n = vertices.size();
        if (n < 3) return false;
        boolean inside = false;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double[] a = vertices.get(i);
            double[] b = vertices.get(j);
            if ((a[1] > z) != (b[1] > z)
                    && x < (b[0] - a[0]) * (z - a[1]) / (b[1] - a[1]) + a[0]) {
                inside = !inside;
            }
        }
        return inside;
    }

    public List<double[]> getVertices() {
        return Collections.unmodifiableList(vertices);
    }
}
