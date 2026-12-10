package ru.urfu.sport.chart;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import ru.urfu.sport.model.RegionCount;

import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class RegionChartBuilder {
    private RegionChartBuilder() { }

    /** Вариант A: все регионы. */
    public static void saveAllRegions(List<RegionCount> data, Path file) throws IOException {
        JFreeChart chart = buildChart("Количество объектов спорта по регионам", data);
        save(chart, 1300, 150 + 20 * data.size(), file);
    }

    /** Вариант B: только topN регионов с наибольшим количеством объектов. */
    public static void saveTopRegions(List<RegionCount> data, int topN, Path file) throws IOException {
        List<RegionCount> top = new ArrayList<>(data.subList(0, Math.min(topN, data.size())));
        JFreeChart chart = buildChart(topN + " регионов с наибольшим количеством объектов спорта", top);
        save(chart, 1100, 150 + 30 * top.size(), file);
    }

    private static JFreeChart buildChart(String title, List<RegionCount> data) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (RegionCount rc : data) {
            dataset.addValue(rc.getCount(), "Объекты спорта", rc.getRegionName());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                title,
                "Регион",
                "Количество объектов спорта",
                dataset,
                PlotOrientation.HORIZONTAL,
                false, true, false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.getRangeAxis().setUpperMargin(0.08); // место под подписи значений

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setSeriesPaint(0, new Color(52, 120, 190));
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator());
        renderer.setDefaultItemLabelsVisible(true);
        return chart;
    }

    private static void save(JFreeChart chart, int width, int height, Path file) throws IOException {
        Files.createDirectories(file.getParent());
        ChartUtils.saveChartAsPNG(file.toFile(), chart, width, height);
        System.out.println("Диаграмма сохранена: " + file);
    }
}