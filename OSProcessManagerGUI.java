import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

class Process {
    int pid;
    String name;
    Process parent;
    java.util.List<Process> children = new ArrayList<>();
    Stack<String> callStack = new Stack<>();

    public Process(int pid, String name, Process parent) {
        this.pid = pid;
        this.name = name;
        this.parent = parent;
    }

    public void addChild(Process child) {
        children.add(child);
    }

    public String displayHierarchy(String indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("PID: ").append(pid).append(", Name: ").append(name).append("\n");
        for (Process child : children) {
            sb.append(child.displayHierarchy(indent + "  "));
        }
        return sb.toString();
    }
}

public class OSProcessManagerGUI extends JFrame {

    private JTextField txtName = new JTextField(10);
    private JTextField txtPID = new JTextField(5);
    private JTextField txtFunc = new JTextField(10);
    private JTextArea outputArea = new JTextArea(15, 50);

    private Queue<Process> readyQueue = new LinkedList<>();
    private LinkedList<Process> ioQueue = new LinkedList<>();
    private Map<Integer, Process> processMap = new HashMap<>();
    private int pidCounter = 1;
    private Process root = null; // No init process at the start

    public OSProcessManagerGUI() {
        setTitle("OS Process Manager");
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Top Panel
        JPanel top = new JPanel();
        top.add(new JLabel("Name:"));
        top.add(txtName);
        top.add(new JLabel("PID:"));
        top.add(txtPID);
        top.add(new JLabel("Function:"));
        top.add(txtFunc);

        JButton btnCreate = new JButton("Create");
        JButton btnCall = new JButton("Call Func");
        JButton btnIO = new JButton("Request I/O");
        JButton btnCompleteIO = new JButton("Complete I/O");
        JButton btnTerminate = new JButton("Terminate");
        JButton btnShow = new JButton("Show State");

        top.add(btnCreate);
        top.add(btnCall);
        top.add(btnIO);
        top.add(btnCompleteIO);
        top.add(btnTerminate);
        top.add(btnShow);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // Button Actions
        btnCreate.addActionListener(e -> {
            String name = txtName.getText();
            Process parent = null;

            if (!txtPID.getText().isEmpty()) {
                parent = processMap.get(Integer.parseInt(txtPID.getText()));
            }

            Process newP = createProcess(name, parent);

            // First process becomes the root
            if (root == null) root = newP;

            outputArea.append("Created process: " + newP.pid + "\n");
        });

        btnCall.addActionListener(e -> {
            int pid = Integer.parseInt(txtPID.getText());
            Process p = processMap.get(pid);
            if (p != null) {
                p.callStack.push(txtFunc.getText());
                outputArea.append("Process " + pid + " called " + txtFunc.getText() + "\n");
            }
        });

        btnIO.addActionListener(e -> {
            int pid = Integer.parseInt(txtPID.getText());
            Process p = processMap.get(pid);
            if (p != null && readyQueue.remove(p)) {
                ioQueue.add(p);
                outputArea.append("Process " + pid + " moved to I/O\n");
            }
        });

        btnCompleteIO.addActionListener(e -> {
            int pid = Integer.parseInt(txtPID.getText());
            Process p = processMap.get(pid);
            if (p != null && ioQueue.remove(p)) {
                readyQueue.add(p);
                outputArea.append("Process " + pid + " back to Ready Queue\n");
            }
        });

        btnTerminate.addActionListener(e -> {
            int pid = Integer.parseInt(txtPID.getText());
            Process p = processMap.remove(pid);
            if (p != null) {
                readyQueue.remove(p);
                ioQueue.remove(p);
                if (p.parent != null) p.parent.children.remove(p);
                outputArea.append("Process " + pid + " terminated\n");
                if (p == root) root = null; // reset root if root is deleted
            }
        });

        btnShow.addActionListener(e -> {
            outputArea.append("\n--- Ready Queue ---\n");
            for (Process p : readyQueue)
                outputArea.append("PID: " + p.pid + ", " + p.name + "\n");

            outputArea.append("\n--- I/O Queue ---\n");
            for (Process p : ioQueue)
                outputArea.append("PID: " + p.pid + ", " + p.name + "\n");

            outputArea.append("\n--- Process Tree ---\n");
            if (root != null)
                outputArea.append(root.displayHierarchy(""));
            else
                outputArea.append("(No processes created yet)\n");
            outputArea.append("\n--------------------\n");
        });

        pack();
        setVisible(true);
    }

    private Process createProcess(String name, Process parent) {
        Process p = new Process(pidCounter++, name, parent);
        processMap.put(p.pid, p);
        if (parent != null) parent.addChild(p);
        readyQueue.add(p);
        return p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(OSProcessManagerGUI::new);
    }
}
