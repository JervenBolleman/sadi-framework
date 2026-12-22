package org.sadiframework.utils.uniprot;

/**
 * Thin wrapper mirroring the uniprotjapi convention of exposing scalar
 * fields via a {@code getValue()} accessor, so servlet code written
 * against that API needs minimal changes.
 */
public record Value<T>(T value)
{
	public T getValue()
	{
		return value;
	}

	@Override
	public String toString()
	{
		return String.valueOf(value);
	}
}
