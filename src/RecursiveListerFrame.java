import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.Arrays;

/**
 * Swing GUI that lets the user pick a directory with a JFileChooser and then
 * recursively lists every file inside it and all of its sub-directories.
 */
public class RecursiveListerFrame extends JFrame
{
    private final JTextArea outputArea = new JTextArea(25, 60);
    private final JLabel statusLabel = new JLabel("Click Start to choose a directory.");

    private int fileCount;
    private int dirCount;

    public RecursiveListerFrame()
    {
        super("Recursive File Lister");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPnl = new JPanel(new BorderLayout(10, 10));
        mainPnl.setBorder(new EmptyBorder(12, 12, 12, 12));

        mainPnl.add(createTitlePanel(), BorderLayout.NORTH);
        mainPnl.add(createDisplayPanel(), BorderLayout.CENTER);
        mainPnl.add(createControlPanel(), BorderLayout.SOUTH);

        add(mainPnl);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createTitlePanel()
    {
        JPanel titlePnl = new JPanel(new GridLayout(2, 1));
        JLabel titleLbl = new JLabel("Recursive File Lister", SwingConstants.CENTER);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLbl.setForeground(new Color(0xE0, 0x1E, 0x37));

        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        titlePnl.add(titleLbl);
        titlePnl.add(statusLabel);
        return titlePnl;
    }

    private JScrollPane createDisplayPanel()
    {
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        outputArea.setMargin(new Insets(6, 6, 6, 6));
        JScrollPane scroller = new JScrollPane(outputArea);
        scroller.setBorder(BorderFactory.createTitledBorder("Files"));
        return scroller;
    }

    private JPanel createControlPanel()
    {
        JPanel controlPnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));

        JButton startBtn = new JButton("Start");
        startBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        startBtn.addActionListener(e -> chooseDirectory());

        JButton quitBtn = new JButton("Quit");
        quitBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        quitBtn.addActionListener(e -> System.exit(0));

        controlPnl.add(startBtn);
        controlPnl.add(quitBtn);
        return controlPnl;
    }

    /** Shows a JFileChooser that only allows directories, then lists the chosen one. */
    private void chooseDirectory()
    {
        JFileChooser chooser = new JFileChooser(new File(System.getProperty("user.dir")));
        chooser.setDialogTitle("Choose a directory to list");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        {
            listDirectory(chooser.getSelectedFile());
        }
    }

    /** Clears the text area and lists everything under the given directory. */
    public void listDirectory(File dir)
    {
        fileCount = 0;
        dirCount = 0;
        StringBuilder sb = new StringBuilder();
        sb.append(dir.getAbsolutePath()).append("\n");

        listFiles(dir, 1, sb);

        outputArea.setText(sb.toString());
        outputArea.setCaretPosition(0);
        statusLabel.setText(String.format("Listed %d files in %d sub-directories of %s",
                fileCount, dirCount, dir.getName()));
    }

    /**
     * Recursive method. A plain file is the terminal condition: it is just
     * printed. A directory is printed and then this method calls itself on
     * every entry inside that directory.
     */
    private void listFiles(File dir, int depth, StringBuilder sb)
    {
        File[] entries = dir.listFiles();
        if (entries == null)   // no permission to read this folder
        {
            sb.append(indent(depth)).append("(access denied)\n");
            return;
        }
        Arrays.sort(entries);

        for (File f : entries)
        {
            if (f.isDirectory())
            {
                dirCount++;
                sb.append(indent(depth)).append("[").append(f.getName()).append("]\n");
                listFiles(f, depth + 1, sb);
            }
            else
            {
                fileCount++;
                sb.append(indent(depth)).append(f.getName()).append("\n");
            }
        }
    }

    private String indent(int depth)
    {
        return "    ".repeat(depth);
    }
}
