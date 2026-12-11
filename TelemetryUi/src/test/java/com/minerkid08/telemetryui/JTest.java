package com.minerkid08.telemetryui;

class JTest
{
	static void main()
	{
		Ui ui = new Ui(new ConsoleInput(), new ConsoleOutput(20, 20));

		IntPtr a = new IntPtr();
		IntPtr step = new IntPtr(1);
		IntPtr b = new IntPtr();
		IntPtr c = new IntPtr();
		FloatPtr d = new FloatPtr();
		BoolPtr e = new BoolPtr();
		IntPtr f = new IntPtr();

		String[] items = {"thing 1", "thing 2", "thing 3", "thing 4", "thing 5"};

		int power = 0;

		while (true)
		{
			ui.newFrame();

			if (ui.button("exit"))
				return;

			ui.dropdown("items", f, items);

			ui.intInput("a", a, step.value);
			int prevStep = step.value;
			if (ui.intInput("step", step, 1, 1, 10000))
			{
				if (prevStep > step.value)
					power--;
				if (prevStep < step.value)
					power++;
				if (power < 0)
					power = 0;
				step.value = (int) Math.pow(10, power);
			}

			if (ui.treeNode("something", false))
			{
				ui.intInput("b", b, 1);
				if (b.value > 2)
					ui.intInput("c", c, 1);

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
}