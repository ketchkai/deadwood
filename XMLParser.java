import java.io.File;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.ParserConfigurationException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XMLParser {

    private static final String OFFICE_DISPLAY_NAME  = "Casting Office";
    private static final String OFFICE_XML_TAG       = "office";
    private static final String TRAILER_DISPLAY_NAME = "Trailers";
    private static final String TRAILER_XML_TAG      = "trailer";

    private static final int UPGRADE_TABLE_ROWS = 5;
    private static final int UPGRADE_TABLE_COLS = 2;
    private static final int UPGRADE_COL_DOLLAR = 0;
    private static final int UPGRADE_COL_CREDIT = 1;
    private static final int UPGRADE_MIN_RANK   = 2;

    // parse board.xml into an array of Area objects
    public Area[] parseBoard(String filepath) throws ParserConfigurationException {
        Document doc = loadDocument(filepath);
        if (doc == null) return null;

        Element root = doc.getDocumentElement();

        // pass 1: construct every Area, keyed by name, remembering its neighbor strings
        Map<String, Area> areasByName = new HashMap<>();
        List<Area> orderedAreas = new ArrayList<>();
        Map<String, String[]> neighborNamesByArea = new HashMap<>();

        // sets
        for (Element setEl : elementsByTag(root, "set")) {
            Set set = buildSet(setEl);
            registerArea(set, setEl, areasByName, orderedAreas, neighborNamesByArea);
        }

        // casting office
        Element officeEl = firstByTag(root, OFFICE_XML_TAG);
        if (officeEl != null) {
            CastingOffice office = new CastingOffice(extractUpgradeTable(officeEl));
            office.setArea(parseRect(directChildByTag(officeEl, "area")));
            registerArea(office, officeEl, areasByName, orderedAreas, neighborNamesByArea);
        }

        // trailers
        Element trailerEl = firstByTag(root, TRAILER_XML_TAG);
        if (trailerEl != null) {
            Trailers trailers = new Trailers();
            trailers.setArea(parseRect(directChildByTag(trailerEl, "area")));
            registerArea(trailers, trailerEl, areasByName, orderedAreas, neighborNamesByArea);
        }

        // pass 2: resolve each neighbor name to an Area reference
        for (Area area : orderedAreas) {
            wireAdjacency(area, neighborNamesByArea.get(area.getName()), areasByName);
        }

        return orderedAreas.toArray(new Area[0]);
    }

    // parse cards.xml into an array of SceneCard objects
    public SceneCard[] parseCards(String filepath) throws ParserConfigurationException {
        Document doc = loadDocument(filepath);
        if (doc == null) return null;

        List<Element> cardEls = elementsByTag(doc.getDocumentElement(), "card");
        SceneCard[] cards = new SceneCard[cardEls.size()];
        for (int i = 0; i < cardEls.size(); i++) {
            cards[i] = buildSceneCard(cardEls.get(i));
        }
        return cards;
    }

    // building game objects from XML elements

    private Set buildSet(Element setEl) {
        String name = setEl.getAttribute("name");

        // maxShots = number of <take> elements inside <takes>
        int maxShots = 0;
        Element takesEl = firstByTag(setEl, "takes");
        if (takesEl != null) {
            maxShots = elementsByTag(takesEl, "take").size();
        }

        OffCardRole[] offCardRoles = buildOffCardRoles(setEl);
        Set set = new Set(name, maxShots, offCardRoles);

        set.setArea(parseRect(directChildByTag(setEl, "area")));

        // shot-marker slots, one per <take>/<area>
        if (takesEl != null) {
            List<Element> takeEls = elementsByTag(takesEl, "take");
            java.awt.Rectangle[] takeAreas = new java.awt.Rectangle[takeEls.size()];
            for (int i = 0; i < takeEls.size(); i++) {
                takeAreas[i] = parseRect(firstByTag(takeEls.get(i), "area"));
            }
            set.setTakeAreas(takeAreas);
        } else {
            set.setTakeAreas(new java.awt.Rectangle[0]);
        }

        return set;
    }

    private SceneCard buildSceneCard(Element cardEl) {
        String title = cardEl.getAttribute("name");
        int budget   = parseIntAttr(cardEl, "budget", 0);
        String image = cardEl.getAttribute("img");

        String sceneDescription = "";
        int sceneNumber = 0;
        Element sceneEl = firstByTag(cardEl, "scene");
        if (sceneEl != null) {
            sceneDescription = sceneEl.getTextContent().trim();
            sceneNumber = parseIntAttr(sceneEl, "number", 0);
        }

        OnCardRole[] onCardRoles = buildOnCardRoles(cardEl);
        return new SceneCard(title, budget, onCardRoles, sceneDescription, sceneNumber, image);
    }

    private OffCardRole[] buildOffCardRoles(Element setEl) {
        Element partsEl = firstByTag(setEl, "parts");
        if (partsEl == null) return new OffCardRole[0];

        List<Element> partEls = elementsByTag(partsEl, "part");
        OffCardRole[] roles = new OffCardRole[partEls.size()];
        for (int i = 0; i < partEls.size(); i++) {
            roles[i] = (OffCardRole) buildRole(partEls.get(i), false);
        }
        return roles;
    }

    private OnCardRole[] buildOnCardRoles(Element cardEl) {
        // <card> holds <part> directly
        List<Element> partEls = elementsByTag(cardEl, "part");
        OnCardRole[] roles = new OnCardRole[partEls.size()];
        for (int i = 0; i < partEls.size(); i++) {
            roles[i] = (OnCardRole) buildRole(partEls.get(i), true);
        }
        return roles;
    }

    // build either OnCardRole or OffCardRole from <part> element
    private Role buildRole(Element partEl, boolean onCard) {
        String name = partEl.getAttribute("name");
        int level   = parseIntAttr(partEl, "level", 1);
        Element lineEl = firstByTag(partEl, "line");
        String line = lineEl == null ? "" : lineEl.getTextContent().trim();
        Role role = onCard ? new OnCardRole(name, level, line) : new OffCardRole(name, level, line);
        role.setArea(parseRect(firstByTag(partEl, "area")));
        return role;
    }

    // extract the 5x2 upgrade table from <office> element
    private Integer[][] extractUpgradeTable(Element officeEl) {
        Element upgradesEl = firstByTag(officeEl, "upgrades");
        if (upgradesEl == null) return null;

        Integer[][] table = new Integer[UPGRADE_TABLE_ROWS][UPGRADE_TABLE_COLS];
        for (Element upgradeEl : elementsByTag(upgradesEl, "upgrade")) {
            int level    = parseIntAttr(upgradeEl, "level", 0);
            int amount   = parseIntAttr(upgradeEl, "amt", 0);
            String currency = upgradeEl.getAttribute("currency");

            int row = level - UPGRADE_MIN_RANK;
            if (row < 0 || row >= UPGRADE_TABLE_ROWS) continue;

            if ("dollar".equalsIgnoreCase(currency)) {
                table[row][UPGRADE_COL_DOLLAR] = amount;
            } else if ("credit".equalsIgnoreCase(currency)) {
                table[row][UPGRADE_COL_CREDIT] = amount;
            }
        }
        return table;
    }

    // connecting areas to neighbors

    // stash new Area in all three tracking structures
    private void registerArea(Area area, Element xmlEl, Map<String, Area> byName, List<Area> ordered, Map<String, String[]> neighborNames) {
        byName.put(area.getName(), area);
        ordered.add(area);
        neighborNames.put(area.getName(), readNeighborNames(xmlEl));
    }

    // resolve a list of neighbor names into Area references and set them on the area
    private void wireAdjacency(Area area, String[] neighborNames, Map<String, Area> byName) {
        if (neighborNames == null) return;

        Area[] adjacent = new Area[neighborNames.length];
        for (int i = 0; i < neighborNames.length; i++) {
            adjacent[i] = byName.get(toDisplayName(neighborNames[i]));
        }
        area.setAdjacentAreas(adjacent);
    }

    // translate XML tags ("office", "trailer") to the display names used as map keys
    private String toDisplayName(String xmlName) {
        if (OFFICE_XML_TAG.equals(xmlName))  return OFFICE_DISPLAY_NAME;
        if (TRAILER_XML_TAG.equals(xmlName)) return TRAILER_DISPLAY_NAME;
        return xmlName;
    }

    private String[] readNeighborNames(Element parent) {
        Element neighborsEl = firstByTag(parent, "neighbors");
        if (neighborsEl == null) return new String[0];

        List<Element> neighborEls = elementsByTag(neighborsEl, "neighbor");
        String[] names = new String[neighborEls.size()];
        for (int i = 0; i < neighborEls.size(); i++) {
            names[i] = neighborEls.get(i).getAttribute("name");
        }
        return names;
    }

    // XML helpers

    private Document loadDocument(String filepath) throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = null;
        try {
            doc = builder.parse(new File(filepath));
            doc.getDocumentElement().normalize();
        } catch (Exception ex) {
            System.out.println("XML parse failure");
            ex.printStackTrace();
        }
        return doc;
    }

    // all descendant elements with the given tag, as a List for easier iteration
    private List<Element> elementsByTag(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        List<Element> out = new ArrayList<>(nodes.getLength());
        for (int i = 0; i < nodes.getLength(); i++) {
            out.add((Element) nodes.item(i));
        }
        return out;
    }

    private Element firstByTag(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        return nodes.getLength() == 0 ? null : (Element) nodes.item(0);
    }

    // first DIRECT child element with the given tag (not any descendant)
    // needed for a <set>'s own <area>, which must not be confused with the nested <area>s inside <takes> or <parts>
    private Element directChildByTag(Element parent, String tag) {
        org.w3c.dom.Node child = parent.getFirstChild();
        while (child != null) {
            if (child.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE
                    && tag.equals(child.getNodeName())) {
                return (Element) child;
            }
            child = child.getNextSibling();
        }
        return null;
    }

    // parse an <area x= y= w= h=> element into a java.awt.Rectangle
    private java.awt.Rectangle parseRect(Element areaEl) {
        if (areaEl == null) return null;
        int x = parseIntAttr(areaEl, "x", 0);
        int y = parseIntAttr(areaEl, "y", 0);
        int w = parseIntAttr(areaEl, "w", 0);
        int h = parseIntAttr(areaEl, "h", 0);
        return new java.awt.Rectangle(x, y, w, h);
    }

    private int parseIntAttr(Element el, String name, int defaultValue) {
        String raw = el.getAttribute(name);
        if (raw == null || raw.isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
