package ro.newtab.menteno.core.dto.request;

import lombok.Data;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

@Data
public class CreateReportDataRequest {
    private String startDate;
    private String endDate;
    private String today;
    private BufferedImage logo;
    private int wot = 0;
    private int wou = 0;
    private int won = 0;
    private long asu = 0;
    private long asn = 0;
    private long seu = 0;
    private long sen = 0;
    List<CategoryChartElement> cat = new ArrayList<>();
    List<RoomsChartElement> rooms = new ArrayList<>();
    List<ReportCategory> ct = new ArrayList<>();
}
