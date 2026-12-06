package com.minerkid08.telemetryui

fun main()
{
	val input = ConsoleInput();
	val output = ConsoleOutput(20, 20);
	val ui = Ui(input, output);

	val a = IntPtr();
	val b = IntPtr();
	val c = IntPtr();
	val d = FloatPtr();
	val e = BoolPtr();
	val f = IntPtr();

	val items = ArrayList<String>();
	items.add("thing 1");
	items.add("thing 2");
	items.add("thing 3");
	items.add("thing 4");
	items.add("thing 5");

	while (true)
	{
		input.update();
		print("\u001B[H\u001B[2J");

		if (ui.button("exit"))
			return;
		ui.dropdown("items", f, items);

		ui.intInput("a", a, 1);
		ui.intInput("a1", a, 10);
		ui.intInput("a2", a, 100);
		ui.intInput("a3", a, 1000);
		ui.intInput("a4", a, 10000);
		ui.seperator();

		if (ui.treeNode("something", false))
		{
			ui.intInput("b", b, 1);
			if (b.value > 2)
				ui.intInput("c", c, 1);
			ui.text("text");

			if (ui.treeNode("something else", false))
			{
				ui.text("some text :)");
				ui.floatInput("d", d, 0.5f);
				ui.sameLine();
				ui.checkbox("e", e);
				ui.treePop();
			}
			ui.treePop();
		}
		ui.update();
	}
}