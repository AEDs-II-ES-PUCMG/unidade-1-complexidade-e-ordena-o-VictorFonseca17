import java.util.Comparator;

/** Ordenação lexicográfica pela descrição do produto. */
public class ComparadorPorDescricao implements Comparator<Produto> {

    @Override
    public int compare(Produto o1, Produto o2) {
        return o1.getDescricao().compareTo(o2.getDescricao());
    }
}
