package ru.finanalytics.marketdata.fund.service;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import ru.finanalytics.marketdata.fund.model.MoexDailyCandle;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class MoexFundDailyCandlesXmlParser {

    public List<MoexDailyCandle> parse(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setExpandEntityReferences(false);
            factory.setNamespaceAware(false);

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xml)));

            Element candlesData = findDataBlock(document, "candles");
            if (candlesData == null) {
                return List.of();
            }

            NodeList rows = candlesData.getElementsByTagName("row");
            List<MoexDailyCandle> result = new ArrayList<>(rows.getLength());

            for (int i = 0; i < rows.getLength(); i++) {
                Element row = (Element) rows.item(i);

                LocalDate beginDate = parseDate(attr(row, "begin"));
                BigDecimal close = parseDecimal(attr(row, "close"));

                if (beginDate != null && close != null && close.compareTo(BigDecimal.ZERO) > 0) {
                    result.add(new MoexDailyCandle(beginDate, close));
                }
            }

            return result;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse MOEX fund daily candles XML", ex);
        }
    }

    private Element findDataBlock(Document document, String dataId) {
        NodeList dataNodes = document.getElementsByTagName("data");

        for (int i = 0; i < dataNodes.getLength(); i++) {
            Element data = (Element) dataNodes.item(i);
            if (dataId.equals(data.getAttribute("id"))) {
                return data;
            }
        }

        return null;
    }

    private String attr(Element row, String name) {
        String value = row.getAttribute(name);
        if (value == null) {
            return null;
        }
        value = value.trim();
        return value.isEmpty() ? null : value;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value.substring(0, 10));
    }

    private BigDecimal parseDecimal(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return new BigDecimal(value);
    }
}