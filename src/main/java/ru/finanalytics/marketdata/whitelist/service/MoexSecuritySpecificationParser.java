package ru.finanalytics.marketdata.whitelist.service;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import ru.finanalytics.marketdata.whitelist.model.MoexSecurityLookupResult;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

@Component
public class MoexSecuritySpecificationParser {

    public MoexSecurityLookupResult parse(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setExpandEntityReferences(false);
            factory.setNamespaceAware(false);

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xml)));

            NodeList rowNodes = document.getElementsByTagName("row");

            for (int i = 0; i < rowNodes.getLength(); i++) {
                Element row = (Element) rowNodes.item(i);

                String secid = attr(row, "secid");
                String shortName = attr(row, "shortname");

                if (secid != null && !secid.isBlank()) {
                    return new MoexSecurityLookupResult(true, secid, shortName);
                }
            }

            return new MoexSecurityLookupResult(false, null, null);
        } catch (Exception ex) {
            return new MoexSecurityLookupResult(false, null, null);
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
}