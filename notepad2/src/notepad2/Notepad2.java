package notepad2;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.filechooser.*;
import java.io.*;

public class Notepad2 extends JFrame {
    private JTextArea textArea; //resets text area, and duplicates menu
    private String clipboard;
    private File currentFile;

    public Notepad2() {
        initializeUI(); //sets title and loads image catches if image is not found sets bounds and default operation 
        setupMenuBar(); //sets bar file, edit,help, background
        setupTextArea(); //
    }

    private void initializeUI() {
        setTitle("Notepad");
        try {
            ImageIcon notepadIcon = new ImageIcon(ClassLoader.getSystemResource("imagesN/notepad_image.png"));
            setIconImage(notepadIcon.getImage());
        } catch (Exception e) {
            System.err.println("Icon image not found");
        }
        setBounds(400, 200, 400, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar(); // built in class of java so no need to declare them
        menuBar.setBackground(Color.WHITE);

        menuBar.add(createFileMenu());
        menuBar.add(createEditMenu());
        menuBar.add(createHelpMenu());

        setJMenuBar(menuBar);
    }

    private JMenu createFileMenu() {
        JMenu fileMenu = new JMenu("File"); // built in
        fileMenu.setFont(new Font("AERIAL", Font.PLAIN, 14));

        fileMenu.add(createMenuItem("New", KeyEvent.VK_N, this::handleNew)); // method reference operator, simplifies passing methods as arguments
        fileMenu.add(createMenuItem("Open", KeyEvent.VK_O, this::handleOpen)); // when clicked call the method of current object
        fileMenu.add(createMenuItem("Save", KeyEvent.VK_S, this::handleSave));
        fileMenu.add(createMenuItem("Print", KeyEvent.VK_P, this::handlePrint));
        fileMenu.addSeparator();
        fileMenu.add(createMenuItem("Exit", KeyEvent.VK_ESCAPE, e -> System.exit(0)));

        return fileMenu;
    }

    private JMenu createEditMenu() {
        JMenu editMenu = new JMenu("Edit");
        editMenu.setFont(new Font("AERIAL", Font.PLAIN, 14));

        editMenu.add(createMenuItem("Copy", KeyEvent.VK_C, this::handleCopy)); // shortcut to add method as argument
        editMenu.add(createMenuItem("Paste", KeyEvent.VK_V, this::handlePaste));
        editMenu.add(createMenuItem("Cut", KeyEvent.VK_X, this::handleCut));
       // editMenu.add(createMenuItem("Emoji", KeyEvent.VK_E, this:: handleEmoji));
        editMenu.addSeparator();
        editMenu.add(createMenuItem("Select All", KeyEvent.VK_A, this::handleSelectAll));

        return editMenu;
    }

    private JMenu createHelpMenu() {
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setFont(new Font("AERIAL", Font.PLAIN, 14));
        helpMenu.add(createMenuItem("Help", KeyEvent.VK_H, this::showHelp));
        return helpMenu;
    }

    private JMenuItem createMenuItem(String text, int keyEvent, ActionListener listener) {
        JMenuItem menuItem = new JMenuItem(text);
        menuItem.addActionListener(listener);
        menuItem.setAccelerator(KeyStroke.getKeyStroke(keyEvent, ActionEvent.CTRL_MASK));
        return menuItem;
    }

    private void setupTextArea() {
        textArea = new JTextArea();
        textArea.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        textArea.setLineWrap(true);//line forwards into next line
        textArea.setWrapStyleWord(true);////lets the whole word be forwarded to next line if long

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane);
    }

    // Action handlers
    private void handleNew(ActionEvent e) {//e is action event and java always requires passing actionevent to action listener method
        textArea.setText("");// method signature so parameter is e
        currentFile = null;
    }

    private void handleOpen(ActionEvent e) {
        JFileChooser fileChooser = createFileChooser("Open");
        fileChooser.setAcceptAllFileFilterUsed(false);//first blocks all file 
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Only .txt files", "txt");//only allows calling of txt files 
        fileChooser.addChoosableFileFilter(filter);//calls the above line

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFile = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(currentFile))) {
                textArea.read(reader, null);
            } catch (IOException ex) {
                showError("Error opening file: " + ex.getMessage());
            }
        }
    }

    private void handleSave(ActionEvent e) {
        if (currentFile == null) {
            JFileChooser fileChooser = createFileChooser("Save");
            //createFileChooser is method that creates a new FileChooser and sets title as name 
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                currentFile = new File(fileChooser.getSelectedFile() + ".txt");
            } else {
                return;
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile))) {
            textArea.write(writer);
        } catch (IOException ex) {
            showError("Error saving file: " + ex.getMessage());
        }
    }

    private void handlePrint(ActionEvent e) {
        try {
            textArea.print();
        } 
        catch (Exception ex) {
            showError("Error printing: " + ex.getMessage());
        }
    }

    private void handleCopy(ActionEvent e) {
        clipboard = textArea.getSelectedText();
    }

    private void handlePaste(ActionEvent e) {
        if (clipboard != null) {
            textArea.insert(clipboard, textArea.getCaretPosition());
        }
    }

    private void handleCut(ActionEvent e) {
        handleCopy(e);
        textArea.replaceRange("", textArea.getSelectionStart(), textArea.getSelectionEnd());
    }
    
   /* private void handleEmoji(ActionEvent e) {
        JDialog EmojiPicker = new JDialog (this,"Select Emoji", false);//false interact with main while dialog is open, name of caller/frame owner
        EmojiPicker.setLayout(new GridLayout(5,5) );
        
    }
*/

    private void handleSelectAll(ActionEvent e) {
        textArea.selectAll();
    }

    private void showHelp(ActionEvent e) {
        JOptionPane.showMessageDialog(this, """
                                            Notepad Help
                                            
                                            Ctrl+N: New file
                                            Ctrl+O: Open file
                                            Ctrl+S: Save file
                                            Ctrl+P: Print
                                            Ctrl+C: Copy
                                            Ctrl+V: Paste
                                            Ctrl+X: Cut
                                            Ctrl+A: Select All""",
            "Help", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private JFileChooser createFileChooser(String title) {
        JFileChooser fileChooser = new JFileChooser("D:/Java");
        fileChooser.setDialogTitle(title);
        return fileChooser;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { // edt event dispatch thread can modify GUI, this allows the edt to work after everything is compiled  
            Notepad2 notepad = new Notepad2();
            notepad.setVisible(true);
        });
    }    
}
