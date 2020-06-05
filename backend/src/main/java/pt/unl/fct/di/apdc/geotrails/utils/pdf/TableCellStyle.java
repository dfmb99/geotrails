package pt.unl.fct.di.apdc.geotrails.utils.pdf;

import java.awt.Color;

import org.apache.pdfbox.pdmodel.font.PDFont;

import be.quodlibet.boxable.HorizontalAlignment;
import be.quodlibet.boxable.VerticalAlignment;
import be.quodlibet.boxable.line.LineStyle;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TableCellStyle {

	LineStyle lineStyle;
	Color backgroudColor, textColor;
	Float fontSize, lineSpacing;
	HorizontalAlignment horizontal;
	VerticalAlignment vertical;
	PDFont font;
}