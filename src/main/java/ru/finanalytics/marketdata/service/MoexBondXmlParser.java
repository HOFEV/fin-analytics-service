package ru.finanalytics.marketdata.service;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import ru.finanalytics.marketdata.model.MoexBondRawRecord;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class MoexBondXmlParser {

    public List<MoexBondRawRecord> parseSecuritiesRows(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setExpandEntityReferences(false);
            factory.setNamespaceAware(false);

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xml)));

            NodeList rowNodes = document.getElementsByTagName("row");
            List<MoexBondRawRecord> result = new ArrayList<>(rowNodes.getLength());

            for (int i = 0; i < rowNodes.getLength(); i++) {
                Element row = (Element) rowNodes.item(i);

                result.add(new MoexBondRawRecord(
                        attr(row, "SECID"),
                        attr(row, "BOARDID"),
                        attr(row, "SHORTNAME"),
                        attr(row, "SECNAME"),
                        decimal(attr(row, "PREVWAPRICE")),
                        decimal(attr(row, "YIELDATPREVWAPRICE")),
                        decimal(attr(row, "COUPONVALUE")),
                        decimal(attr(row, "PREVPRICE")),
                        integer(attr(row, "LOTSIZE")),
                        decimal(attr(row, "FACEVALUE")),
                        attr(row, "STATUS"),
                        date(attr(row, "MATDATE")),
                        integer(attr(row, "COUPONPERIOD")),
                        decimal(attr(row, "PREVLEGALCLOSEPRICE")),
                        attr(row, "ISIN"),
                        attr(row, "CURRENCYID"),
                        decimal(attr(row, "COUPONPERCENT")),
                        attr(row, "BONDTYPE")
                ));
            }

            return result;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse MOEX bonds XML", ex);
        }
    }

    private String attr(Element row, String name) {
        String value = row.getAttribute(name);
        if (value == null) {
            return null;
        }
        value = value.trim();
        return value.isEmpty() ? null : value;
    }

    private BigDecimal decimal(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return new BigDecimal(value);
    }

    private Integer integer(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Integer.valueOf(value);
    }

    private LocalDate date(String value) {
        if (value == null || value.isBlank() || "0000-00-00".equals(value)) {
            return null;
        }
        return LocalDate.parse(value);
    }
}