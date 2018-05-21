/*
 * Copyright (c) CISIAD, UNED, Spain,  2018. Licensed under the GPLv3 licence
 * Unless required by applicable law or agreed to in writing,
 * this code is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.utilityCalculator;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.utilityCalculator.UtilityCalculator.TuningUtilities;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UtilityReport {

	public UtilityReport() {

	}

	/**
	 * Save a tuning list as an xlsx file
	 * @param filename
	 * @param bestSequence
	 * @throws IOException
	 */
	public void saveTuningList(String filename, List<Tuning> bestSequence) throws IOException {
		// create a workbook
		XSSFWorkbook wb = new XSSFWorkbook();
		// create a sheet
		XSSFSheet sheet = wb.createSheet("data");
		// Write header
		// Create a row to put the names of the variables
		Row headerRow = sheet.createRow((short) 0);
		// Create a row for the sub header
		/* Attributes */
		XSSFFont font = wb.createFont();
		font.setFontName("Calibri");

		XSSFCellStyle headerStyle = wb.createCellStyle();
		headerStyle.setFont(font);

		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		headerStyle.setAlignment(HorizontalAlignment.CENTER);

		// HEADER
		Cell variableHCell = headerRow.createCell(0);
		variableHCell.setCellValue(new XSSFRichTextString("Variable"));
		variableHCell.setCellStyle(headerStyle);

		Cell valueHCell = headerRow.createCell(1);
		valueHCell.setCellValue(new XSSFRichTextString("State"));
		valueHCell.setCellStyle(headerStyle);

		Cell utilityHCell = headerRow.createCell(2);
		utilityHCell.setCellValue(new XSSFRichTextString("Utility"));
		utilityHCell.setCellStyle(headerStyle);

		int rowIndex = 1;
		XSSFCellStyle rowStyle = wb.createCellStyle();
		rowStyle.setFont(font);

		for (Tuning tuningUtility : bestSequence) {
			Row row = sheet.createRow(rowIndex);

			// Variable
			Cell variableCell = row.createCell(0);
			variableCell.setCellValue(new XSSFRichTextString(tuningUtility.getVariable().getName()));
			variableCell.setCellStyle(rowStyle);

			// State
			Cell valueCell = row.createCell(1);
			valueCell.setCellValue(new XSSFRichTextString(tuningUtility.getState()));
			valueCell.setCellStyle(rowStyle);

			// Utility
			Cell cell = row.createCell(2);
			cell.setCellValue(tuningUtility.getUtility());
			cell.setCellStyle(rowStyle);

			++rowIndex;
		}

		//Auto size columns
		for (short i = 0; i <= 3; ++i) {
			sheet.autoSizeColumn(i);
		}

		// dump to file
		// Write the output to a file
		FileOutputStream fileOut = new FileOutputStream(filename);
		wb.write(fileOut);
		fileOut.close();

	}

	public void saveAllUtilities(String filename, ArrayList<TuningUtilities> tuningUtilities) throws IOException {
		// create a workbook
		XSSFWorkbook wb = new XSSFWorkbook();
		// create a sheet
		XSSFSheet sheet = wb.createSheet("data");
		// Write header
		// Create a row to put the names of the variables
		Row headerRow = sheet.createRow((short) 0);
		// Create a row for the sub header
		/* Attributes */
		XSSFFont font = wb.createFont();
		font.setFontName("Calibri");

		XSSFCellStyle headerStyle = wb.createCellStyle();
		headerStyle.setFont(font);
		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		headerStyle.setAlignment(HorizontalAlignment.CENTER);

		// HEADER
		Cell variableHCell = headerRow.createCell(0);
		variableHCell.setCellValue(new XSSFRichTextString("Variable"));
		variableHCell.setCellStyle(headerStyle);

		Cell valueHCell = headerRow.createCell(1);
		valueHCell.setCellValue(new XSSFRichTextString("State"));
		valueHCell.setCellStyle(headerStyle);

		TuningUtilities sampleTuningUtilities = tuningUtilities.get(0);
		int colIndex = 2;
		for (Variable variable : sampleTuningUtilities.getUtilities().keySet()) {
			Cell utilityHCell = headerRow.createCell(colIndex);
			utilityHCell.setCellValue(new XSSFRichTextString(variable.getName()));
			utilityHCell.setCellStyle(headerStyle);
			++colIndex;
		}

		int rowIndex = 1;
		XSSFCellStyle rowStyle = wb.createCellStyle();
		rowStyle.setFont(font);

		for (TuningUtilities tuningUtility : tuningUtilities) {
			Row row = sheet.createRow(rowIndex);

			// Variable
			Cell variableCell = row.createCell(0);
			variableCell.setCellValue(new XSSFRichTextString(tuningUtility.getVariable().getName()));
			variableCell.setCellStyle(rowStyle);

			// State
			Cell valueCell = row.createCell(1);
			valueCell.setCellValue(new XSSFRichTextString(tuningUtility.getState()));
			valueCell.setCellStyle(rowStyle);

			colIndex = 2;
			for (Variable variable : sampleTuningUtilities.getUtilities().keySet()) {
				// Utility
				Cell cell = row.createCell(colIndex);
				cell.setCellValue(tuningUtility.getUtilities().get(variable));
				cell.setCellStyle(rowStyle);
				++colIndex;
			}

			++rowIndex;
		}

		//Auto size columns
		for (short i = 0; i <= 3; ++i) {
			sheet.autoSizeColumn(i);
		}

		// dump to file
		// Write the output to a file
		FileOutputStream fileOut = new FileOutputStream(filename);
		wb.write(fileOut);
		fileOut.close();

	}

	// xls instead of xslx
//	public void saveTuningList(String filename, List<Tuning> bestSequence) throws IOException {
//		// create a workbook
//		HSSFWorkbook wb = new HSSFWorkbook();
//		// create a sheet
//		HSSFSheet sheet = wb.createSheet("data");
//		// Write header
//		// Create a row to put the names of the variables
//		HSSFRow headerRow = sheet.createRow((short) 0);
//		// Create a row for the sub header
//		/* Attributes */
//		HSSFFont font = wb.createFont();
//		font.setFontName("Calibri");
//
//		HSSFCellStyle headerStyle = wb.createCellStyle();
//		headerStyle.setFont(font);
//
//		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//		headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
//		headerStyle.setAlignment(HorizontalAlignment.CENTER);
//
//		// HEADER
//		HSSFCell variableHCell = headerRow.createCell(0);
//		variableHCell.setCellValue(new HSSFRichTextString("Variable"));
//		variableHCell.setCellStyle(headerStyle);
//
//		HSSFCell valueHCell = headerRow.createCell(1);
//		valueHCell.setCellValue(new HSSFRichTextString("State"));
//		valueHCell.setCellStyle(headerStyle);
//
//		HSSFCell utilityHCell = headerRow.createCell(2);
//		utilityHCell.setCellValue(new HSSFRichTextString("Utility"));
//		utilityHCell.setCellStyle(headerStyle);
//
//		int rowIndex = 1;
//		HSSFCellStyle rowStyle = wb.createCellStyle();
//		rowStyle.setFont(font);
//
//		for (Tuning tuningUtility : bestSequence) {
//			HSSFRow row = sheet.createRow(rowIndex);
//
//			// Variable
//			HSSFCell variableCell = row.createCell(0);
//			variableCell.setCellValue(new HSSFRichTextString(tuningUtility.getVariable().getName()));
//			variableCell.setCellStyle(rowStyle);
//
//			// State
//			HSSFCell valueCell = row.createCell(1);
//			valueCell.setCellValue(new HSSFRichTextString(tuningUtility.getState()));
//			valueCell.setCellStyle(rowStyle);
//
//			// Utility
//			HSSFCell cell = row.createCell(2);
//			cell.setCellValue(tuningUtility.getUtility());
//			cell.setCellStyle(rowStyle);
//
//			++rowIndex;
//		}
//
//		//Auto size columns
//		for (short i = 0; i <= 3; ++i) {
//			sheet.autoSizeColumn(i);
//		}
//
//		// dump to file
//		// Write the output to a file
//		FileOutputStream fileOut = new FileOutputStream(filename);
//		wb.write(fileOut);
//		fileOut.close();
//
//	}
//
//	public void saveAllUtilities(String filename, ArrayList<TuningUtilities> tuningUtilities) throws IOException {
//		// create a workbook
//		HSSFWorkbook wb = new HSSFWorkbook();
//		// create a sheet
//		HSSFSheet sheet = wb.createSheet("data");
//		// Write header
//		// Create a row to put the names of the variables
//		HSSFRow headerRow = sheet.createRow((short) 0);
//		// Create a row for the sub header
//		/* Attributes */
//		HSSFFont font = wb.createFont();
//		font.setFontName("Calibri");
//
//		HSSFCellStyle headerStyle = wb.createCellStyle();
//		headerStyle.setFont(font);
//		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//		headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
//		headerStyle.setAlignment(HorizontalAlignment.CENTER);
//
//		// HEADER
//		HSSFCell variableHCell = headerRow.createCell(0);
//		variableHCell.setCellValue(new HSSFRichTextString("Variable"));
//		variableHCell.setCellStyle(headerStyle);
//
//		HSSFCell valueHCell = headerRow.createCell(1);
//		valueHCell.setCellValue(new HSSFRichTextString("State"));
//		valueHCell.setCellStyle(headerStyle);
//
//		TuningUtilities sampleTuningUtilities = tuningUtilities.get(0);
//		int colIndex = 2;
//		for (Variable variable : sampleTuningUtilities.getUtilities().keySet()) {
//			HSSFCell utilityHCell = headerRow.createCell(colIndex);
//			utilityHCell.setCellValue(new HSSFRichTextString(variable.getName()));
//			utilityHCell.setCellStyle(headerStyle);
//			++colIndex;
//		}
//
//		int rowIndex = 1;
//		HSSFCellStyle rowStyle = wb.createCellStyle();
//		rowStyle.setFont(font);
//
//		for (TuningUtilities tuningUtility : tuningUtilities) {
//			HSSFRow row = sheet.createRow(rowIndex);
//
//			// Variable
//			HSSFCell variableCell = row.createCell(0);
//			variableCell.setCellValue(new HSSFRichTextString(tuningUtility.getVariable().getName()));
//			variableCell.setCellStyle(rowStyle);
//
//			// State
//			HSSFCell valueCell = row.createCell(1);
//			valueCell.setCellValue(new HSSFRichTextString(tuningUtility.getState()));
//			valueCell.setCellStyle(rowStyle);
//
//			colIndex = 2;
//			for (Variable variable : sampleTuningUtilities.getUtilities().keySet()) {
//				// Utility
//				HSSFCell cell = row.createCell(colIndex);
//				cell.setCellValue(tuningUtility.getUtilities().get(variable));
//				cell.setCellStyle(rowStyle);
//				++colIndex;
//			}
//
//			++rowIndex;
//		}
//
//		//Auto size columns
//		for (short i = 0; i <= 3; ++i) {
//			sheet.autoSizeColumn(i);
//		}
//
//		// dump to file
//		// Write the output to a file
//		FileOutputStream fileOut = new FileOutputStream(filename);
//		wb.write(fileOut);
//		fileOut.close();
//
//	}
}
