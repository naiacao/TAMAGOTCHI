package domain;

import java.util.List;

import javax.swing.table.DefaultTableModel;

public class ModeloTablaRanking extends DefaultTableModel{


	private static final long serialVersionUID = 1L;
	private List<Object[]> ranking;
	private String[] columnas = {"POS.", "JUGADOR", "PUNTUACIÓN"};
	public ModeloTablaRanking(List<Object[]> ranking) {
		// TODO Auto-generated constructor stub
		this.ranking = ranking;	
	}

	@Override
	public int getRowCount() {
		// TODO Auto-generated method stub
		if (ranking != null) {
            return ranking.size();
        }
		return 0;
	}

	@Override
	public int getColumnCount() {
		// TODO Auto-generated method stub
		return columnas.length;
	}

	@Override
	public String getColumnName(int column) {
		// TODO Auto-generated method stub
		return columnas[column];
	}

	@Override
	public boolean isCellEditable(int row, int column) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Object getValueAt(int row, int column) {
		// TODO Auto-generated method stub
		if (column == 0) {
			return row+1;
		} else if (column== 1) {
			return ranking.get(row)[0];
		} else {
			return ranking.get(row)[1] + " pts"; 
		}
	}

}
