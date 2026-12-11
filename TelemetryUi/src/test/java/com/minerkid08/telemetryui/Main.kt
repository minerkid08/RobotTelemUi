package com.minerkid08.telemetryui

class CustomWidget(id: String, private val value: BoolPtr) : UiElement(id)
{
	override fun render(renderer: Renderer, selected: Boolean)
	{
		renderer.addLine("$id: ${if (value.value) "[M]" else "[B]"}", selected);
	}

	override fun update(input: UiInput, selected: Boolean): Boolean
	{
		if (!selected)
			return false;
		if (input.getRight())
		{
			value.value = !value.value;
			return true;
		}
		return false;
	}
}

fun main()
{
	val ui = Ui(ConsoleInput(), ConsoleOutput(20, 20));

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
		ui.newFrame();

		if (ui.button("exit"))
			return;
		ui.dropdown("items", f, items.toTypedArray());

		ui.intInput("a0", a, 1);
		ui.intInput("a1", a, 10);
		ui.intInput("a2", a, 100);
		ui.intInput("a3", a, 1000);
		ui.intInput("a4", a, 10000);
		ui.seperatorText("custom");
		ui.custom(CustomWidget::class.java, "c", { label -> CustomWidget(label, e) }, {});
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
		ui.endFrame();
	}
}