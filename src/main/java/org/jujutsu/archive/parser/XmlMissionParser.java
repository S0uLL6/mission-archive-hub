package org.jujutsu.archive.parser;

import org.jujutsu.archive.model.*;
import org.springframework.stereotype.Component;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * XML-парсер на DOM. normalize() склеивает соседние текстовые узлы
 * во избежание пустых getTextContent.
 */
@Component
public class XmlMissionParser implements MissionParser {

    @Override
    public boolean supports(String filename) {
        return filename != null && filename.toLowerCase().endsWith(".xml");
    }

    @Override
    public String formatName() { return "xml"; }

    @Override
    public Mission parse(InputStream input) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(input);
        doc.getDocumentElement().normalize();
        Element root = doc.getDocumentElement();

        Mission m = new Mission();
        m.setMissionId(getText(root, "missionId"));
        m.setDate(getText(root, "date"));
        m.setLocation(getText(root, "location"));
        m.setOutcome(getText(root, "outcome"));
        m.setDamageCost(parseLong(getText(root, "damageCost")));
        m.setNote(parseNote(root));
        m.setCurse(parseCurse(root));
        m.setSorcerers(parseSorcerers(root));
        m.setTechniques(parseTechniques(root));
        return m;
    }

    private String parseNote(Element root) {
        String n = getText(root, "note");
        return n.isBlank() ? null : n;
    }

    private Curse parseCurse(Element root) {
        NodeList nodes = root.getElementsByTagName("curse");
        if (nodes.getLength() == 0) return null;
        Element el = (Element) nodes.item(0);
        return new Curse(getText(el, "name"), getText(el, "threatLevel"));
    }

    private List<Sorcerer> parseSorcerers(Element root) {
        List<Sorcerer> list = new ArrayList<>();
        NodeList nodes = root.getElementsByTagName("sorcerer");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element el = (Element) nodes.item(i);
            list.add(new Sorcerer(getText(el, "name"), getText(el, "rank")));
        }
        return list;
    }

    private List<Technique> parseTechniques(Element root) {
        List<Technique> list = new ArrayList<>();
        NodeList nodes = root.getElementsByTagName("technique");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element el = (Element) nodes.item(i);
            list.add(new Technique(
                    getText(el, "name"),
                    getText(el, "type"),
                    getText(el, "owner"),
                    parseLong(getText(el, "damage"))
            ));
        }
        return list;
    }

    private String getText(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        if (nl.getLength() == 0) return "";
        return nl.item(0).getTextContent().trim();
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s); }
        catch (NumberFormatException e) { return 0; }
    }
}
