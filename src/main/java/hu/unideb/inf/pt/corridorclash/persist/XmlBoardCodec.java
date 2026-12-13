package hu.unideb.inf.pt.corridorclash.persist;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Coordinate;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Orientation;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * XML level codec using the JDK DOM API (no extra JAXB dependency).
 */
public final class XmlBoardCodec implements BoardCodec {

    /**
     * Creates the codec.
     */
    public XmlBoardCodec() {
        // stateless
    }

    @Override
    public String format() {
        return "xml";
    }

    @Override
    public Board read(String text) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Document doc = f.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
            Element root = doc.getDocumentElement();
            int rows = Integer.parseInt(root.getAttribute("rows"));
            int cols = Integer.parseInt(root.getAttribute("cols"));
            Board board = new Board(rows, cols);
            board.setExitA(ExitPortal.parse(root.getAttribute("exitA")));
            board.setExitB(ExitPortal.parse(root.getAttribute("exitB")));
            NodeList list = root.getElementsByTagName("vehicle");
            for (int i = 0; i < list.getLength(); i++) {
                Element e = (Element) list.item(i);
                String id = e.getAttribute("id");
                int length = Integer.parseInt(e.getAttribute("length"));
                Orientation o = Orientation.valueOf(e.getAttribute("orientation").toUpperCase(Locale.ROOT));
                Coordinate at = Coordinate.parse(e.getAttribute("at"));
                VehicleRole role = VehicleRole.valueOf(e.getAttribute("role").toUpperCase(Locale.ROOT));
                board.add(new Vehicle(id, length, o, at.col(), at.row(), role));
            }
            board.validateIntegrity();
            return board;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid XML level: " + e.getMessage(), e);
        }
    }

    @Override
    public String write(Board board) {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element root = doc.createElement("board");
            root.setAttribute("rows", Integer.toString(board.rows()));
            root.setAttribute("cols", Integer.toString(board.cols()));
            root.setAttribute("exitA", board.exitA().toSpec());
            root.setAttribute("exitB", board.exitB().toSpec());
            for (Vehicle v : board.vehicles()) {
                Element e = doc.createElement("vehicle");
                e.setAttribute("id", v.id());
                e.setAttribute("length", Integer.toString(v.length()));
                e.setAttribute("orientation", v.orientation().name());
                e.setAttribute("at", new Coordinate(v.startCol(), v.startRow()).toAlgebraic());
                e.setAttribute("role", v.role().name());
                root.appendChild(e);
            }
            doc.appendChild(root);
            Transformer t = TransformerFactory.newInstance().newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            StringWriter w = new StringWriter();
            t.transform(new DOMSource(doc), new StreamResult(w));
            return w.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot write XML: " + e.getMessage(), e);
        }
    }
}
