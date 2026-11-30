package net.minecraft.client.resources.model;

import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

public class ModelResourceLocation extends ResourceLocation
{
    private static final String NORMAL = "normal";
    private static final ConcurrentHashMap<String, ModelResourceLocation> BY_RAW = new ConcurrentHashMap<>(8192);
    private static final ConcurrentHashMap<String, ConcurrentHashMap<String, ModelResourceLocation>> BY_BASE = new ConcurrentHashMap<>(8192);
    private static final ConcurrentHashMap<String, ModelResourceLocation> CANONICAL = new ConcurrentHashMap<>(8192);

    private final String variant;
    private final int fullHash;
    private String fullStr;

    protected ModelResourceLocation(int unused, String... parts)
    {
        super(0, parts[0], parts[1]);
        String v = parts[2];
        this.variant = (v == null || v.isEmpty()) ? NORMAL : lower(v);
        this.fullHash = 31 * super.hashCode() + this.variant.hashCode();
    }

    public ModelResourceLocation(String name)
    {
        this(0, parsePathString(name));
    }

    public ModelResourceLocation(ResourceLocation loc, String variant)
    {
        this(loc.toString(), variant);
    }

    public ModelResourceLocation(String base, String variant)
    {
        this(0, parsePathString(base + '#' + (variant == null ? NORMAL : variant)));
    }

    public static ModelResourceLocation of(String raw)
    {
        ModelResourceLocation m = BY_RAW.get(raw);

		if (m != null) {
			return m;
		}

        m = canonical(new ModelResourceLocation(raw));
        ModelResourceLocation prev = BY_RAW.putIfAbsent(raw, m);
        return prev != null ? prev : m;
    }

    public static ModelResourceLocation of(String base, String variant)
    {
        ConcurrentHashMap<String, ModelResourceLocation> byVariant = BY_BASE.get(base);

        if (byVariant == null)
        {
            ConcurrentHashMap<String, ModelResourceLocation> created = new ConcurrentHashMap<>(8);
            byVariant = BY_BASE.putIfAbsent(base, created);

            if (byVariant == null)
            {
                byVariant = created;
            }
        }

        String key = variant == null ? NORMAL : variant;
        ModelResourceLocation m = byVariant.get(key);

        if (m != null)
        {
            return m;
        }

        m = canonical(new ModelResourceLocation(base, variant));
        ModelResourceLocation prev = byVariant.putIfAbsent(key, m);
        return prev != null ? prev : m;
    }

    public static ModelResourceLocation of(ResourceLocation loc, String variant)
    {
        return of(loc.toString(), variant);
    }

    private static ModelResourceLocation canonical(ModelResourceLocation m)
    {
        ModelResourceLocation prev = CANONICAL.putIfAbsent(m.toString(), m);
        return prev != null ? prev : m;
    }

    protected static String[] parsePathString(String s)
    {
        String[] astring = new String[] {null, s, null};
        int i = s.indexOf(35);
        String base = s;

        if (i >= 0)
        {
            astring[2] = s.substring(i + 1);

            if (i > 1)
            {
                base = s.substring(0, i);
            }
        }

        String[] split = ResourceLocation.splitObjectName(base);
        astring[0] = split[0];
        astring[1] = split[1];
        return astring;
    }

    public String getVariant()
    {
        return this.variant;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o)
        {
            return true;
        }
        else if (!(o instanceof ModelResourceLocation))
        {
            return false;
        }
        else
        {
            ModelResourceLocation m = (ModelResourceLocation) o;
            return this.fullHash == m.fullHash && super.equals(o) && this.variant.equals(m.variant);
        }
    }

    @Override
    public int hashCode()
    {
        return this.fullHash;
    }

    @Override
    public String toString()
    {
        String s = this.fullStr;

        if (s == null)
        {
            this.fullStr = s = super.toString() + '#' + this.variant;
        }

        return s;
    }
}