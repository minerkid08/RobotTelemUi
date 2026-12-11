package com.minerkid08.telemetryui

class Renderer(private val output: UiOutput)
{
	private var indentCount = -1;
	private var sameLine = false;
	private var line = "";

	private var currentLine = 0;
	private var selectedLine = 0;
	private var startLine = 0;
	private val screenWidth = output.getWidth();
	private val screenHeight = output.getHeight();
	private val lines = ArrayList<String>();
	private val seperatorLine = "-".repeat(screenWidth);

	fun addLine(line: String, selected: Boolean)
	{
		if (indentCount == -1)
			return;
		if (sameLine)
		{
			if (selected)
				this.line += " >>$line";
			else
				this.line += "   $line";
		}
		else
		{
			if (this.line.isNotEmpty())
			{
				if (lines.size <= currentLine)
					lines.add(this.line);
				else
					lines[currentLine] = this.line;
				currentLine++;
			}
			val str = "  ".repeat(indentCount);
			if (selected)
				this.line = "$str>>$line";
			else
				this.line = "$str  $line";
		}
		sameLine = false;
		if (selected)
			selectedLine = currentLine;
	}

	fun endFrame()
	{
		indentCount = -1;
		sameLine = false;
		if (line.isNotEmpty())
			flushLine();

		if (selectedLine < startLine)
			startLine = selectedLine;
		if (selectedLine >= startLine + screenHeight)
			startLine = selectedLine - screenHeight + 1;

		for (i in startLine until startLine + screenHeight)
		{
			if (i >= lines.size || i >= currentLine)
				break;
			output.addLine(lines[i]);
		}

		output.endFrame();
		currentLine = 0;
	}

	fun addIndent()
	{
		indentCount++;
	}

	fun removeIndent()
	{
		indentCount--;
	}

	fun sameLine()
	{
		sameLine = true;
	}

	fun seperator(text: String? = null)
	{
		flushLine();
		sameLine = false;
		if (indentCount == -1)
			return;

		var line: String;
		if (text == null)
			line = seperatorLine;
		else
		{
			line = "--".repeat(indentCount + 1);
			line = "$line$text".padEnd(screenWidth, '-');
		}
		if (lines.size <= currentLine)
			lines.add(line);
		else
			lines[currentLine] = line;
		currentLine++;
	}

	fun flushLine()
	{
		if (lines.size <= currentLine)
			lines.add(line);
		else
			lines[currentLine] = line;
		line = "";
		currentLine++;
	}
}