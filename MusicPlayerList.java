package javaproject;

//PlaylistManagerGUI.java
//Doubly Linked List playlist with visual nodes and simple play animation
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class MusicPlayerList extends JFrame {
 // DLL node
 static class SongNode {
     String title;
     String artist;
     SongNode prev, next;
     int x, y;
     SongNode(String t, String a) { title = t; artist = a; prev = next = null; x = y = 0; }
 }

 static class PlaylistDLL {
     SongNode head;
     public void addSong(String title, String artist) {
         SongNode n = new SongNode(title, artist);
         if (head == null) { head = n; return; }
         SongNode t = head; while (t.next != null) t = t.next;
         t.next = n; n.prev = t;
     }
     public boolean deleteSong(String title) {
         SongNode t = head;
         while (t != null && !t.title.equalsIgnoreCase(title)) t = t.next;
         if (t == null) return false;
         if (t.prev != null) t.prev.next = t.next; else head = t.next;
         if (t.next != null) t.next.prev = t.prev;
         return true;
     }
     public SongNode search(String title) {
         SongNode t = head; while (t != null) { if (t.title.equalsIgnoreCase(title)) return t; t = t.next; }
         return null;
     }
     public ArrayList<SongNode> toList() {
         ArrayList<SongNode> list = new ArrayList<>();
         SongNode t = head; while (t != null) { list.add(t); t = t.next; }
         return list;
     }
     public void clear() { head = null; }
 }

 private final PlaylistDLL dll = new PlaylistDLL();
 private final PlaylistPanel panel = new PlaylistPanel();
 private final JTextField tfTitle = new JTextField();
 private final JTextField tfArtist = new JTextField();
 private final JTextArea log = new JTextArea(6, 25);

 public MusicPlayerList() {
     super("Music Playlist Manager - DLL Visual");
     setDefaultCloseOperation(EXIT_ON_CLOSE);
     setSize(900,480);
     setLayout(new BorderLayout(8,8));
     setLocationRelativeTo(null);

     JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
     top.add(new JLabel("Title:")); tfTitle.setColumns(12); top.add(tfTitle);
     top.add(new JLabel("Artist:")); tfArtist.setColumns(12); top.add(tfArtist);

     JButton addBtn = new JButton("Add Song"), delBtn = new JButton("Delete Song"), playBtn = new JButton("Play/Stop"), nextBtn = new JButton("Next"), prevBtn = new JButton("Prev");
     top.add(addBtn); top.add(delBtn); top.add(playBtn); top.add(prevBtn); top.add(nextBtn);
     add(top, BorderLayout.NORTH);

     add(new JScrollPane(panel, JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED), BorderLayout.CENTER);
     log.setEditable(false); add(new JScrollPane(log), BorderLayout.EAST);

     // sample songs
     dll.addSong("Morning Sun", "A. Artist"); dll.addSong("Blue Sky", "B. Band"); dll.addSong("Night Ride", "C. Crew");
     panel.relayoutNodes();

     addBtn.addActionListener(e -> {
         String t = tfTitle.getText().trim(), a = tfArtist.getText().trim();
         if (t.isEmpty() || a.isEmpty()) { log("Enter title & artist."); return; }
         if (dll.search(t) != null) { log("Song exists."); return; }
         dll.addSong(t,a);
         panel.animateInsert(t);
         log("Added: " + t);
         tfTitle.setText(""); tfArtist.setText("");
     });

     delBtn.addActionListener(e -> {
         String t = tfTitle.getText().trim();
         if (t.isEmpty()) { log("Enter title to delete."); return; }
         if (dll.search(t) == null) { log("Song not found."); return; }
         panel.animateDelete(t, () -> {
             dll.deleteSong(t); panel.relayoutNodes(); log("Deleted: " + t);
         });
         tfTitle.setText("");
     });

     // playback controller
     final PlaybackController controller = new PlaybackController();
     playBtn.addActionListener(e -> controller.togglePlay());
     nextBtn.addActionListener(e -> controller.skip(1));
     prevBtn.addActionListener(e -> controller.skip(-1));

     setVisible(true);
 }

 private void log(String s) { log.append(s + "\n"); log.setCaretPosition(log.getDocument().getLength()); }

 // visual playlist panel with animation
 class PlaylistPanel extends JPanel {
     private final int NODE_W = 140, NODE_H = 90;
     private final int GAP = 18;
     private SongNode highlighted = null;
     private SongNode playing = null;
     private Timer pulseTimer;
     private float pulse = 0f; // 0..1

     PlaylistPanel() {
         setBackground(new Color(255,255,250));
         setPreferredSize(new Dimension(800, 160));
     }

     public void relayoutNodes() {
         java.util.ArrayList<SongNode> list = dll.toList();
         int totalW = list.size() * (NODE_W + GAP) + GAP;
         int x = GAP, y = 30;
         for (SongNode s : list) { s.x = x; s.y = y; x += NODE_W + GAP; }
         setPreferredSize(new Dimension(Math.max(800, totalW), 160));
         revalidate(); repaint();
     }

     public void animateInsert(String title) {
         relayoutNodes();
         SongNode n = dll.search(title);
         if (n == null) return;
         int startX = getWidth() + 80;
         int endX = n.x;
         n.x = startX;
         int dist = startX - endX;
         int steps = 28; int delay = 12;
         Timer t = new Timer(delay, null);
         final int[] s = {0};
         t.addActionListener(ev -> {
             s[0]++; double frac = s[0]/(double)steps; n.x = startX - (int)(dist*frac); repaint();
             if (s[0] >= steps) { t.stop(); n.x = endX; relayoutNodes(); }
         });
         t.start();
     }

     public void animateDelete(String title, Runnable callback) {
         SongNode n = dll.search(title);
         if (n == null) return;
         int startY = n.y;
         int steps = 20; int delay = 12;
         Timer t = new Timer(delay, null);
         final int[] s = {0};
         t.addActionListener(ev -> {
             s[0]++; n.y = startY - (int)(30 * (s[0]/(double)steps)); repaint();
             if (s[0] >= steps) { t.stop(); callback.run(); }
         });
         t.start();
     }

     public void setHighlight(SongNode s) { highlighted = s; repaint(); }
     public void setPlaying(SongNode s) { playing = s; repaint(); }

     protected void paintComponent(Graphics gg) {
         super.paintComponent(gg);
         Graphics2D g = (Graphics2D) gg;
         g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
         java.util.ArrayList<SongNode> list = dll.toList();
         if (list.isEmpty()) {
             g.setColor(Color.GRAY); g.setFont(new Font("SansSerif", Font.ITALIC, 14));
             g.drawString("Playlist is empty. Add songs to start.", 20, 40); return;
         }
         // draw connections
         for (int i=0;i<list.size()-1;i++) {
             SongNode a = list.get(i), b = list.get(i+1);
             int x1 = a.x + NODE_W, y1 = a.y + NODE_H/2;
             int x2 = b.x, y2 = b.y + NODE_H/2;
             g.setColor(new Color(180,180,180)); g.setStroke(new BasicStroke(2));
             g.drawLine(x1, y1, x2, y2);
             // arrow
             Polygon p = new Polygon(); int ax=(x1+x2)/2; int ay=y1;
             p.addPoint(ax-6, ay-6); p.addPoint(ax+6, ay-6); p.addPoint(ax, ay+6); g.fill(p);
         }
         // draw nodes
         for (SongNode s : list) {
             int x=s.x, y=s.y;
             // playing pulse
             if (s == playing) {
                 g.setColor(new Color(255,250,200)); g.fillRoundRect(x-6, y-6, NODE_W+12, NODE_H+12, 12,12);
             }
             g.setColor(new Color(200,230,255)); g.fillRoundRect(x, y, NODE_W, NODE_H, 12,12);
             g.setColor(new Color(40,90,150)); g.setStroke(new BasicStroke(2)); g.drawRoundRect(x, y, NODE_W, NODE_H, 12,12);
             g.setColor(Color.BLACK); g.setFont(new Font("SansSerif", Font.BOLD, 13));
             int tw = g.getFontMetrics().stringWidth(s.title);
             g.drawString(s.title, x + (NODE_W-tw)/2, y+28);
             g.setFont(new Font("SansSerif", Font.PLAIN, 12));
             int aw = g.getFontMetrics().stringWidth(s.artist);
             g.drawString(s.artist, x + (NODE_W-aw)/2, y+50);
             if (s == highlighted) {
                 g.setColor(new Color(220,40,40)); g.drawRoundRect(x-2,y-2,NODE_W+4,NODE_H+4,14,14);
             }
         }
     }
 }

 // playback animation controller
 class PlaybackController {
     private boolean playing = false;
     private SongNode current = null;
     private Timer playTimer;

     PlaybackController() {
         playTimer = new Timer(900, null);
         playTimer.addActionListener(e -> {
             if (current == null) current = dll.head;
             else current = current.next;
             panel.setPlaying(current);
             if (current == null) { stopPlaying(); log("Reached end of playlist."); }
             else log("Playing: " + current.title + " - " + current.artist);
         });
     }
     public void togglePlay() {
         if (!playing) startPlaying(); else stopPlaying();
     }
     private void startPlaying() {
         if (dll.head == null) { log("Playlist empty."); return; }
         playing = true; current = dll.head; panel.setPlaying(current); log("Playing: " + current.title);
         playTimer.start();
     }
     private void stopPlaying() {
         playing = false; playTimer.stop(); panel.setPlaying(null); current = null; log("Playback stopped.");
     }
     public void skip(int dir) {
         if (dll.head == null) { log("Playlist empty."); return; }
         if (current == null) current = dll.head;
         else if (dir > 0 && current.next != null) current = current.next;
         else if (dir < 0 && current.prev != null) current = current.prev;
         panel.setPlaying(current); log("Now: " + (current==null ? "none" : current.title));
     }
 }

 public static void main(String[] args) {
     SwingUtilities.invokeLater(() -> {
         MusicPlayerList g = new MusicPlayerList();
         g.setVisible(true);
         g.panel.relayoutNodes();
     });
 }
}
