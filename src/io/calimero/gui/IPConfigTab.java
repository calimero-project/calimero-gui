/*
    Calimero GUI - A graphical user interface for the Calimero 3 tools
    Copyright (c) 2006, 2026 B. Malinowsky

    This program is free software; you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation; either version 2 of the License, or
    (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program; if not, write to the Free Software
    Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA

    Linking this library statically or dynamically with other modules is
    making a combined work based on this library. Thus, the terms and
    conditions of the GNU General Public License cover the whole
    combination.

    As a special exception, the copyright holders of this library give you
    permission to link this library with independent modules to produce an
    executable, regardless of the license terms of these independent
    modules, and to copy and distribute the resulting executable under terms
    of your choice, provided that you also meet, for each linked independent
    module, the terms and conditions of the license of that module. An
    independent module is a module which is not derived from or based on
    this library. If you modify this library, you may extend this exception
    to your version of the library, but you are not obligated to do so. If
    you do not wish to do so, delete this exception statement from your
    version.
*/

package io.calimero.gui;

import java.util.ArrayList;
import java.util.List;

import io.calimero.IndividualAddress;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;

import io.calimero.KNXIllegalArgumentException;
import io.calimero.internal.Executor;
import io.calimero.tools.IPConfig;

/**
 * @author B. Malinowsky
 */
class IPConfigTab extends BaseTabLayout
{
	IPConfigTab(final CTabFolder tf, final ConnectArguments args)
	{
		super(tf, "KNX IP configuration of " + args.friendlyName(), "Connecting to", true, args);

		final TableColumn pid = new TableColumn(list, SWT.LEFT);
		pid.setText("Property ID");
		pid.setWidth(50);
		final TableColumn pidName = new TableColumn(list, SWT.LEFT);
		pidName.setText("Name");
		pidName.setWidth(150);
		final TableColumn value = new TableColumn(list, SWT.LEFT);
		value.setText("Value");
		value.setWidth(200);
		enableColumnAdjusting();

		readConfig();
	}

	private void readConfig()
	{
		final List<String> args = new ArrayList<>(connect.getArgs(true));
		asyncAddLog("Using command line: " + String.join(" ", args));

		try {
			final IPConfig config = new IPConfig(args.toArray(new String[0])) {
				@Override
				public void run() {
					Main.asyncExec(() -> setHeaderInfoPhase("Query configuration from"));
					super.run();
				}

				@Override
				protected void onConfiguration(final IndividualAddress device, final String friendlyName, final IpConfigProperty property) {
					Main.asyncExec(() -> {
						if (list.isDisposed())
							return;
						final var i = new TableItem(list, SWT.NONE);
						i.setText(new String[] { Integer.toString(property.pid()), property.name(), property.value().orElse("n/a") });
					});
				}

				@Override
				protected void onCompletion(final Exception thrown, final boolean canceled) {
					Main.asyncExec(() -> setHeaderInfoPhase("Configuration received from"));
				}
			};
			Executor.execute(config);
		}
		catch (final KNXIllegalArgumentException e) {
			asyncAddLog("error: " + e.getMessage());
		}
	}
}
