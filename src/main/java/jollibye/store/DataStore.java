package jollibye.store;

public interface DataStore {
    LoadReport load(CemeteryState state);

    void save(CemeteryState state);
}
