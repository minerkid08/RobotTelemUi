package com.minerkid08.telemetryui

class ConsoleInput : UiInput
{
	private var up = false;
	private var down = false;
	private var left = false;
	private var right = false;

	override fun update()
	{
		up = false;
		down = false;
		left = false;
		right = false;
		val str = readln();
		if (str.isEmpty())
			return;
		if (str[0] == 'w')
			up = true;
		if (str[0] == 's')
			down = true;
		if (str[0] == 'a')
			left = true;
		if (str[0] == 'd')
			right = true;
	}

	override fun getUp() = up;
	override fun getDown() = down;
	override fun getLeft() = left;
	override fun getRight() = right;
}

class ConsoleOutput(private val width: Int, private val height: Int) : UiOutput
{
	override fun newFrame()
	{
		print("\u001B[H\u001B[2J");
	}

	override fun addLine(line: String)
	{
		println(line);
	}

	override fun endFrame()
	{
		System.out.flush();
	}

	override fun getWidth() = width;
	override fun getHeight() = height;
}