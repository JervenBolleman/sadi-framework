package org.sadiframework.tasks;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;

public class StatusAppender extends AbstractAppender
{
	private final static TaskManager taskManager = TaskManager.getInstance();

	public StatusAppender(String name)
	{
		super(name, null, null, false, Property.EMPTY_ARRAY);
	}

	@Override
	public void append(LogEvent event)
	{
		Task currentTask = taskManager.getTask(Thread.currentThread());
		if (currentTask != null && event.getMessage() != null) {
			String message = event.getMessage().getFormattedMessage();
			if (event.getLevel().intLevel() <= Level.ERROR.intLevel()) {
				Throwable thrown = event.getThrown();
				if (thrown != null)
					currentTask.setError(thrown);
				else
					currentTask.setError(new Exception());
			} else if (event.getLevel().intLevel() <= Level.WARN.intLevel()) {
				currentTask.warn(message);
			}
			currentTask.setStatus(message);
		}
	}
}
