package simulator.factories;

import java.util.*;
import org.json.JSONObject;

public class BuilderBasedFactory<T> implements Factory<T> {

    private Map<String, Builder<T>> builders;
    private List<JSONObject> buildersInfo;

    //Constructor
    public BuilderBasedFactory() {
        // Create a HashMap for builders, and a LinkedList buildersInfo
        builders = new HashMap<String, Builder<T>>();
        buildersInfo = new LinkedList<JSONObject>();
    }

    public BuilderBasedFactory(List<Builder<T>> builders) {
        this();
        // call addBuilder(b) for each builder b in builder
        for (Builder<T> b : builders) {
            addBuilder(b);
        }
    }

    public void addBuilder(Builder<T> b) {
        // add an entry "b.getTypeTag() |−> b" to builders.
        builders.put(b.getTypeTag(), b);
        // add b.getInfo() to buildersInfo
        buildersInfo.add(b.getInfo());
    }

    @Override
    public T createInstance(JSONObject info) {
        if (info == null) {
            throw new IllegalArgumentException("’info’ cannot be null");
        }
        // Look for a builder with a tag equals to info.getString("type"), in the
        //  map _builder, and call its createInstance method and return the result
        // if it is not null. The value you pass to createInstance is the following
        // because 'data' is optional:
        //
        //   info.has("data") ? info.getJSONObject("data") : new JSONObject()

        String type = info.getString("type");
        if (type == null) {
            throw new IllegalArgumentException("the type cannot be null");
        }

        Builder<T> rightbuilder = builders.get(type);
        if (rightbuilder != null) {
            JSONObject data = info.has("data")
                ? info.getJSONObject("data")
                : new JSONObject();
            T object = rightbuilder.createInstance(data);
            if (object != null) {
                return object;
            }
        }
        // If no builder is found or the result is null ...
        throw new IllegalArgumentException(
            "Unrecognized ‘info’:" + info.toString()
        );
    }

    @Override
    public List<JSONObject> getInfo() {
        return Collections.unmodifiableList(buildersInfo);
    }
}
