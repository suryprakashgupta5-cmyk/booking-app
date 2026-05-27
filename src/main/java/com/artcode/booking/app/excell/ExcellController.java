package com.artcode.booking.app.excell;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;
import com.artcode.booking.app.swimming.report.SwimmingReportResponse;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping(RequestMappingConstant.EXCELL)
@RequiredArgsConstructor
public class ExcellController {
	
	private final ActivityExcellService service;
	
	private final SwimmingExcellService excellService;
	
	private static final Logger log = LoggerFactory.getLogger(ExcellController.class);

	
	@GetMapping("/{occuarnceId}")
	public void exportInvoiceExcelFileByInvoiceNo(HttpServletResponse response,
	                                              @PathVariable UUID occuarnceId) throws IOException {
	    log.info("generate excel by occurance id: {}", occuarnceId);

	    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

	    DateFormat dateFormatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
	    String currentDateTime = dateFormatter.format(new Date());

	    String headerKey = "Content-Disposition";
	    String headerValue = "attachment; filename=activity-report-" + currentDateTime + ".xlsx";
	    response.setHeader(headerKey, headerValue);

	    ActivityReportExcellResponse activityReportExcellResponse =
	            this.service.getWaitingOrBookedMember(occuarnceId);

	    InvoiceExcellGenerator excellGenerator = new InvoiceExcellGenerator(activityReportExcellResponse);
	    excellGenerator.generateExcelFile(response);
	}
	
	@GetMapping("/get-swimming-report")
	public void exportSwimmingExcelFileByInvoiceNo(HttpServletResponse response,
			@DateTimeFormat (pattern = "dd-MM-yyyy") LocalDate date ) throws IOException {
	    log.info("generate swimming report excel by date: {}", date);

	    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

	    DateFormat dateFormatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
	    String currentDateTime = dateFormatter.format(new Date());

	    String headerKey = "Content-Disposition";
	    String headerValue = "attachment; filename=swimming-report-" + currentDateTime + ".xlsx";
	    response.setHeader(headerKey, headerValue);

	    List<SwimmingReportResponse> activityReportExcellResponse =
	            this.excellService.getSwimmingReport(date);

	    SwimmingExcellGenerator excellGenerator = new SwimmingExcellGenerator(activityReportExcellResponse);
	    excellGenerator.generateExcelFile(response);
	}


}
