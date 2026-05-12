import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class XMLParser {

    private static final String OFFICE_DISPLAY_NAME = "Casting Office";
    private static final String OFFICE_XML_TAG     = "office";
    private static final String TRAILER_DISPLAY_NAME = "Trailers";
    private static final String TRAILER_XML_TAG     = "trailer";

    public Area[] parseBoard(String filepath) { return null; }

    public SceneCard[] parseCards(String filepath) { return null; }

    public Integer[][] parseUpgradeTable(String filepath) { return null; }

    private Document loadDocument(String filepath) { return null; }
}