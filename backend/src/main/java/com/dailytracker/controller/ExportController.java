package com.dailytracker.controller;

import com.dailytracker.entity.DailyAccounting;
import com.dailytracker.entity.DailyPlan;
import com.dailytracker.entity.DailyExcerpt;
import com.dailytracker.entity.DailySummary;
import com.dailytracker.service.DailyAccountingService;
import com.dailytracker.service.DailyPlanService;
import com.dailytracker.service.DailyExcerptService;
import com.dailytracker.service.DailySummaryService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 数据导出 Controller
 * 支持导出 CSV 格式（可被 Excel 直接打开）
 */
@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportController {

    private final DailyPlanService planService;
    private final DailyAccountingService accountingService;
    private final DailyExcerptService excerptService;
    private final DailySummaryService summaryService;

    /**
     * 导出每日计划（CSV）
     */
    @GetMapping("/plans")
    public void exportPlans(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletResponse response) throws Exception {

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=plans_" + startDate + "_" + endDate + ".csv");
        response.setCharacterEncoding("UTF-8");

        PrintWriter writer = response.getWriter();
        // BOM for Excel UTF-8 support
        writer.write('\ufeff');
        writer.println("日期,标题,优先级,分类,状态,开始时间,结束时间,详细内容");

        List<DailyPlan> plans = planService.listByDateRange(startDate, endDate);
        for (DailyPlan p : plans) {
            writer.printf("%s,\"%s\",%s,%s,%s,%s,%s,\"%s\"%n",
                    p.getPlanDate(),
                    escapeCsv(p.getTitle()),
                    p.getPriority() == 3 ? "高" : p.getPriority() == 2 ? "中" : "低",
                    p.getCategory() != null ? p.getCategory() : "",
                    p.getStatus() == 1 ? "已完成" : "未完成",
                    p.getStartTime() != null ? p.getStartTime() : "",
                    p.getEndTime() != null ? p.getEndTime() : "",
                    escapeCsv(p.getContent() != null ? p.getContent() : ""));
        }
        writer.flush();
    }

    /**
     * 导出每日记账（CSV）
     */
    @GetMapping("/accounting")
    public void exportAccounting(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletResponse response) throws Exception {

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=accounting_" + startDate + "_" + endDate + ".csv");
        response.setCharacterEncoding("UTF-8");

        PrintWriter writer = response.getWriter();
        writer.write('\ufeff');
        writer.println("日期,类型,分类,金额,备注");

        List<DailyAccounting> accountings = accountingService.listByDateRange(startDate, endDate);
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (DailyAccounting a : accountings) {
            String type = a.getType() == 1 ? "收入" : "支出";
            writer.printf("%s,%s,%s,%.2f,\"%s\"%n",
                    a.getRecordDate(), type, a.getCategory(), a.getAmount(),
                    escapeCsv(a.getRemark() != null ? a.getRemark() : ""));
            if (a.getType() == 1) totalIncome = totalIncome.add(a.getAmount());
            else totalExpense = totalExpense.add(a.getAmount());
        }

        writer.println();
        writer.printf(",总收入,,%.2f,%n", totalIncome);
        writer.printf(",总支出,,%.2f,%n", totalExpense);
        writer.printf(",结余,,%.2f,%n", totalIncome.subtract(totalExpense));
        writer.flush();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"").replace("\n", " ").replace("\r", "");
    }
}
