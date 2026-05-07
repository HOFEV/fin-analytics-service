package ru.finanalytics.marketdata.fund.service;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import ru.finanalytics.marketdata.fund.model.MoexFundMarketSnapshot;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.math.BigDecimal;

@Component
public class MoexFundMarketSnapshotXmlParser {

    public MoexFundMarketSnapshot parse(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setExpandEntityReferences(false);
            factory.setNamespaceAware(false);

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xml)));

            Element securitiesRow = firstRowInDataBlock(document, "securities");
            Element marketDataRow = firstRowInDataBlock(document, "marketdata");

            if (securitiesRow == null || marketDataRow == null) {
                throw new IllegalStateException("MOEX fund snapshot does not contain required blocks");
            }

            return new MoexFundMarketSnapshot(
                    attr(securitiesRow, "SECID"),
                    attr(securitiesRow, "BOARDID"),
                    attr(securitiesRow, "SHORTNAME"),
                    attr(securitiesRow, "SECNAME"),
                    attr(securitiesRow, "ISIN"),
                    attr(securitiesRow, "CURRENCYID"),
                    attr(securitiesRow, "STATUS"),
                    integer(attr(securitiesRow, "LOTSIZE")),
                    decimal(attr(securitiesRow, "PREVPRICE")),
                    decimal(attr(securitiesRow, "PREVWAPRICE")),
                    decimal(attr(marketDataRow, "MARKETPRICE")),
                    decimal(attr(marketDataRow, "MARKETPRICE2")),
                    decimal(attr(marketDataRow, "LAST"))
            );
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse MOEX fund market snapshot XML", ex);
        }
    }

    private Element firstRowInDataBlock(Document document, String dataId) {
        NodeList dataNodes = document.getElementsByTagName("data");

        for (int i = 0; i < dataNodes.getLength(); i++) {
            Element data = (Element) dataNodes.item(i);
            if (dataId.equals(data.getAttribute("id"))) {
                NodeList rows = data.getElementsByTagName("row");
                if (rows.getLength() > 0) {
                    return (Element) rows.item(0);
                }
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
}