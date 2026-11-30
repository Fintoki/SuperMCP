package net.minecraft.util;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class ResourceLocation {
	private static final String DEFAULT_DOMAIN = "minecraft";

	private static final ConcurrentHashMap<String, ResourceLocation> BY_RAW = new ConcurrentHashMap<>(16384);
	private static final ConcurrentHashMap<String, ResourceLocation> MINECRAFT_PATHS = new ConcurrentHashMap<>(16384);
	private static final ConcurrentHashMap<String, ConcurrentHashMap<String, ResourceLocation>> BY_DOMAIN = new ConcurrentHashMap<>(
			64);

	protected final String resourceDomain;
	protected final String resourcePath;
	private final int hash;
	private String str;

	protected ResourceLocation(int unused, String... resourceName) {
		String domain = resourceName[0];
		this.resourceDomain = (domain == null || domain.isEmpty()) ? DEFAULT_DOMAIN : lower(domain);
		this.resourcePath = Objects.requireNonNull(resourceName[1]);
		this.hash = 31 * this.resourceDomain.hashCode() + this.resourcePath.hashCode();
	}

	public ResourceLocation(String resourceName) {
		this(0, splitObjectName(resourceName));
	}

	public ResourceLocation(String resourceDomainIn, String resourcePathIn) {
		this(0, resourceDomainIn, resourcePathIn);
	}

	public static ResourceLocation of(String name) {
		ResourceLocation r = BY_RAW.get(name);

		if (r != null) {
			return r;
		}

		String[] parts = splitObjectName(name);
		r = of(parts[0], parts[1]);

		ResourceLocation prev = BY_RAW.putIfAbsent(name, r);
		return prev != null ? prev : r;
	}

	public static ResourceLocation of(String domain, String path) {
		ConcurrentHashMap<String, ResourceLocation> paths;

		if (domain == null || domain.isEmpty() || domain.equals(DEFAULT_DOMAIN)) {
			paths = MINECRAFT_PATHS;
		} else {
			String d = lower(domain);
			paths = BY_DOMAIN.get(d);

			if (paths == null) {
				ConcurrentHashMap<String, ResourceLocation> created = new ConcurrentHashMap<>(256);
				paths = BY_DOMAIN.putIfAbsent(d, created);

				if (paths == null) {
					paths = created;
				}
			}
		}

		ResourceLocation r = paths.get(path);

		if (r != null) {
			return r;
		}

		r = new ResourceLocation(0, domain, path);
		ResourceLocation prev = paths.putIfAbsent(r.resourcePath, r);
		return prev != null ? prev : r;
	}

	protected static String[] splitObjectName(String toSplit) {
		String[] astring = new String[] { null, toSplit };
		int i = toSplit.indexOf(58);

		if (i >= 0) {
			astring[1] = toSplit.substring(i + 1);

			if (i > 1) {
				astring[0] = toSplit.substring(0, i);
			}
		}

		return astring;
	}

	protected static String lower(String s) {
		for (int i = 0, n = s.length(); i < n; i++) {
			if (Character.isUpperCase(s.charAt(i))) {
				return s.toLowerCase(Locale.ROOT);
			}
		}

		return s;
	}

	public String getResourcePath() {
		return this.resourcePath;
	}

	public String getResourceDomain() {
		return this.resourceDomain;
	}

	@Override
	public String toString() {
		String s = this.str;

		if (s == null) {
			this.str = s = this.resourceDomain + ':' + this.resourcePath;
		}

		return s;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		} else if (!(o instanceof ResourceLocation)) {
			return false;
		} else {
			ResourceLocation r = (ResourceLocation) o;
			return this.hash == r.hash && this.resourceDomain.equals(r.resourceDomain)
					&& this.resourcePath.equals(r.resourcePath);
		}
	}

	@Override
	public int hashCode() {
		return this.hash;
	}
}