package silentframe.build;

import java.util.Objects;

/**
 * One API a compiled class refers to: either a class, or a member (method, constructor or field) of a class.
 * Names use the JVM's internal form, e.g. java/lang/Class and java/lang/Class.forName.
 */
public final class ApiReference implements Comparable<ApiReference>
{
	public enum Kind
	{
		CLASS, MEMBER
	}

	private final Kind kind;
	private final String owner;
	private final String name;
	private final String descriptor;

	private ApiReference(Kind kind, String owner, String name, String descriptor)
	{
		this.kind = kind;
		this.owner = owner;
		this.name = name;
		this.descriptor = descriptor;
	}

	public static ApiReference ofClass(String owner)
	{
		return new ApiReference(Kind.CLASS, owner, "", "");
	}

	public static ApiReference ofMember(String owner, String name, String descriptor)
	{
		return new ApiReference(Kind.MEMBER, owner, name, descriptor);
	}

	public Kind getKind()
	{
		return kind;
	}

	public String getOwner()
	{
		return owner;
	}

	/** "owner" for a class, "owner.name" for a member. */
	public String key()
	{
		return kind == Kind.CLASS ? owner : owner + "." + name;
	}

	/** Like {@link #key()}, plus ":descriptor" for a member, so rules can target one overload. */
	public String keyWithDescriptor()
	{
		return kind == Kind.CLASS ? owner : owner + "." + name + ":" + descriptor;
	}

	@Override
	public int compareTo(ApiReference other)
	{
		return keyWithDescriptor().compareTo(other.keyWithDescriptor());
	}

	@Override
	public boolean equals(Object o)
	{
		if (!(o instanceof ApiReference))
		{
			return false;
		}
		ApiReference other = (ApiReference) o;
		return kind == other.kind && owner.equals(other.owner) && name.equals(other.name)
			&& descriptor.equals(other.descriptor);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(kind, owner, name, descriptor);
	}

	@Override
	public String toString()
	{
		return keyWithDescriptor();
	}
}
