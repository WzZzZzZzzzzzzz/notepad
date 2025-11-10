package com.notepadapppppp.notepad;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import ch.qos.logback.core.joran.spi.ActionException;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.event.*;
import java.io.*;

@SpringBootApplication
public class NotepadApplication extends JFrame implements ActionListener {
	private JTextArea textArea;
	private JFileChooser fileChooser;
	private File currentFile;
	private String initialText;

	public NotepadApplication() {
		setTitle("无标题 - Java记事本");
		setSize(800, 600);

		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {

		}

		textArea = new JTextArea();
		initialText = "";
		add(new JScrollPane(textArea));

		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);

		JMenu fileMenu = new JMenu("文件(F)");
		JMenu editMenu = new JMenu("编辑(E)");
		// TODO: 扩展要求：可以在此添加 JMenu formatMenu = new JMenu("格式(O)");
		menuBar.add(fileMenu);
		menuBar.add(editMenu);
		// menuBar.add(formatMenu);

		createFileMenuItems(fileMenu);
		createEditMenuItems(editMenu);
		// createFormatMenuItems(formatMenu); // TODO: 实现扩展要求

		fileChooser = new JFileChooser();
		fileChooser.setFileFilter(new FileNameExtensionFilter("文本文件 (*.txt)", "txt"));

		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				exitApplication();
			}
		});

		setVisible(true);
	}

	private void createMenuItem(JMenu menu, String text, String command) {
		JMenuItem item = new JMenuItem(text);
		item.setActionCommand(command);
		item.addActionListener(this);
		menu.add(item);
	}

	private void createFileMenuItems(JMenu fileMenu) {
		createMenuItem(fileMenu, "新建(N)", "New");
		createMenuItem(fileMenu, "打开(O)...", "Open");
		createMenuItem(fileMenu, "保存(S)", "Save");
		createMenuItem(fileMenu, "另存为(A)...", "SaveAs");
		fileMenu.addSeparator();
		createMenuItem(fileMenu, "退出(X)", "Exit");
	}

	private void createEditMenuItems(JMenu editMenu) {
		createMenuItem(editMenu, "剪切(T)", "Cut");
		createMenuItem(editMenu, "复制(C)", "Copy");
		createMenuItem(editMenu, "粘贴(P)", "Paste");
		editMenu.addSeparator();
		createMenuItem(editMenu, "全选(A)", "SelectAll");
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String command = e.getActionCommand();

		switch (command) {
			case "New":
				handleNew();
				break;
			case "Open":
				handleOpen();
				break;
			case "Save":
				handleSave();
				break;
			case "SaveAs":
				handleSaveAs();
				break;
			case "Exit":
				exitApplication();
				break;
			case "SelectAll":
				textArea.selectAll();
				break;
			case "Copy":
				textArea.copy();
				break;
			case "Cut":
				textArea.cut();
				break;
			case "Paste":
				textArea.paste();
				break;
			default:
				break;
		}
	}

	private boolean isContentModified() {
		return !textArea.getText().equals(initialText);
	}

	private void handleNew() {
		if (isContentModified()) {
			int result = showSaveConfirmationDialog();
			if (result == JOptionPane.CANCEL_OPTION) {
				return;
			} else if (result == JOptionPane.YES_OPTION) {
				if (!handleSave()) {
					return;
				}
			}
		}

		textArea.setText("");
		initialText = "";
		currentFile = null;
		setTitle("无标题 - Java记事本");
	}

	private void handleOpen() {
		if (isContentModified()) {
			int result = showSaveConfirmationDialog();
			if (result == JOptionPane.CANCEL_OPTION) {
				return;
			} else if (result == JOptionPane.YES_OPTION) {
				if (!handleSave()) {
					return;
				}
			}
		}

		if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			File selectedFile = fileChooser.getSelectedFile();
			try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
				textArea.read(reader, null);
				currentFile = selectedFile;
				initialText = textArea.getText();
				setTitle(currentFile.getName() + " - Java记事本");
			} catch (IOException ex) {
				JOptionPane.showMessageDialog(this, "打开文件失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private boolean handleSave() {
		if (currentFile != null) {
			return saveToFile(currentFile);
		} else {
			return handleSaveAs();
		}
	}

	private boolean handleSaveAs() {
		if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
			File selectedFile = fileChooser.getSelectedFile();

			if (!selectedFile.getName().toLowerCase().endsWith(".txt")) {
				selectedFile = new File(selectedFile.getAbsolutePath() + ".txt");
			}

			if (selectedFile.exists()) {
				int confirm = JOptionPane.showConfirmDialog(this,
						"文件已存在，是否覆盖？",
						"确认覆盖",
						JOptionPane.YES_NO_OPTION);
				if (confirm == JOptionPane.NO_OPTION) {
					return false;
				}
			}

			return saveToFile(selectedFile);
		}
		return false;
	}

	private boolean saveToFile(File file) {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
			textArea.write(writer);
			currentFile = file;
			initialText = textArea.getText();
			setTitle(currentFile.getName() + " - Java记事本");
			return true;
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this, "保存文件失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
			return false;
		}
	}

	private int showSaveConfirmationDialog() {
		String fileName = (currentFile != null) ? currentFile.getName() : "无标题";
		return JOptionPane.showConfirmDialog(
				this,
				"文件 \"" + fileName + "\" 已修改，是否保存？",
				"记事本",
				JOptionPane.YES_NO_CANCEL_OPTION);
	}

	private void exitApplication() {
		if (isContentModified()) {
			int result = showSaveConfirmationDialog();

			if (result == JOptionPane.CANCEL_OPTION) {
				return;
			} else if (result == JOptionPane.YES_OPTION) {
				// 用户选择保存
				if (!handleSave()) {
					return;
				}
			}
		}

		System.exit(0);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new NotepadApplication());
	}

}
