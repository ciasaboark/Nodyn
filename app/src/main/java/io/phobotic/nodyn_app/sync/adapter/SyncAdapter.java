/*
 * Copyright (c) 2019 Jonathan Nelson <ciasaboark@gmail.com>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package io.phobotic.nodyn_app.sync.adapter;

import android.content.Context;

import org.jetbrains.annotations.NotNull;

import java.util.List;

import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import io.phobotic.nodyn_app.database.audit.model.Audit;
import io.phobotic.nodyn_app.database.sync.Action;
import io.phobotic.nodyn_app.database.model.Asset;
import io.phobotic.nodyn_app.database.model.FullDataModel;
import io.phobotic.nodyn_app.database.model.MaintenanceRecord;
import io.phobotic.nodyn_app.database.model.User;
import io.phobotic.nodyn_app.sync.ActionSyncListener;

/**
 * Created by Jonathan Nelson on 7/7/17.
 */

public interface SyncAdapter {
    /**
     * Retuns the human readable name of the adapter
     * @return
     */
    String getAdapterName();

    /**
     * Returns a short (one sentance) string describing the adapter.  If additional details are
     * needed they should be included in the SyncAdapters configuration dialog fragment
     * @return
     */
    String getDescription();

    /**
     * Returns the version number for this sync adapter
     * @return
     */
    String getVersion();

    FullDataModel fetchFullModel(Context context) throws SyncException;

    void checkoutAssetTo(Context context, int assetID, String assetTag, int userID, @Nullable Long checkout,
                         @Nullable Long expectedCheckin, @Nullable String notes)
            throws Exception;

    void checkinAsset(Context context, int assetID, String assetTag, @Nullable Long checkinDate,
                      @Nullable String notes) throws Exception;

    void syncActionItems(Context context, List<Action> unsyncedActions, ActionSyncListener listener) throws SyncException;

    List<MaintenanceRecord> getMaintenanceRecords(Context context, Asset asset) throws SyncException,
            SyncNotSupportedException;

    /**
     * Fetches up-to-date information about the specified asset.
     * @param context
     * @param asset
     * @return
     * @throws SyncNotSupportedException if the backend does not support fetching information about
     * individual assets
     * @throws SyncException if any exception is encountered while fetching asset information
     */
    @NotNull Asset getAsset(@NotNull Context context, @NotNull Asset asset) throws SyncNotSupportedException, SyncException;

    /**
     * Fetch all activity records for the specified Asset.  Returned records should not be limited
     * to a specific time period.  All available records for the Asset should be returned, up to
     * the maximum allowed per page by the backend.  If the backend does not support paging then
     * all records should be returned.
     *
     * @param context
     * @param asset
     * @return
     * @throws SyncException
     * @throws SyncNotSupportedException
     */
    ActionHistory getAssetActivity(Context context, @NotNull Asset asset, int page) throws SyncException,
            SyncNotSupportedException;

    /**
     * Fetch all activity records for the specified User.  Returned records should not be limited
     * to a specific time period.  All available records for the User should be returned, up to
     * the maximum allowed per page by the backend.  If the backend does not support paging then
     * all records should be returned.
     *
     * @param context
     * @param user
     * @return
     * @throws SyncException             if the SyncAdapter supports fetching activity records, but an error
     *                                   was encountered
     * @throws SyncNotSupportedException if the SyncAdapter does not support fetching activity
     *                                   records
     */
    ActionHistory getUserActivity(@NotNull Context context, @NotNull User user, int page) throws SyncException,
            SyncNotSupportedException;

    /**
     * Fetch all activity records from the remote host.  Records should be fetched up to the maximum
     * number of days in the past.  If maxDays is omitted then all records up to the maximum allowed
     * by the backend should be returned
     *
     * @param context
     * @param page    the page offset to begin fetching records at
     * @return
     * @throws SyncException             if the SyncAdapter supports fetching activity records, but an error
     *                                   was encountered
     * @throws SyncNotSupportedException if the backend system has no ability to fetch actions
     */
     ActionHistory getActivity(@NotNull Context context, int page) throws SyncException, SyncNotSupportedException;


    /**
     * Fetch all activity records from now back to the UTC epoch cutoff
     * @param context
     * @param cutoff
     * @return
     */
    ActionHistory getActivity(@NotNull Context context, long cutoff) throws SyncException, SyncNotSupportedException;

    /**
     * Fetch all activity records for the previous 30 days.
     *
     * @param context
     * @return
     * @throws SyncException             if the SyncAdapter supports fetching action records but an
     *                                   unrecoverable Exception occurred while fetching action records
     * @throws SyncNotSupportedException if the SyncAdapter does not support pulling action records
     */
    ActionHistory getThirtyDayActivity(@NotNull Context context) throws SyncException, SyncNotSupportedException;

    List<Asset> getAssets(Context context, User user) throws SyncException,
            SyncNotSupportedException;

    @Nullable
    DialogFragment getConfigurationDialogFragment(Context context);

    /**
     * Push the results of an audit to the backend service.  This function is non critical, so
     * adapters that do not support recording audits should only implement a stub method
     * @param context
     * @param audit
     */
    void recordAudit(@NotNull Context context, @NotNull Audit audit);



    /*
    * ADAPTER CAPABILITIES
    * The adapter should return true/false for each of the capabilities.
    * These will be used to determine which parts of the UI should be exposed
    *
    */

    /**
     * Can the adapter return overall checkin/checkout activity for all users/assets?
     * @return
     */
    boolean canFetchActivity();

    /**
     * Can the adapter return checkin/checkout activity for any specific Asset
     * @return
     */
    boolean canFetchAssetActivity();

    /**
     * Can the adapter return checkin/checkout activity for a specific User?
     * @return
     */
    boolean canFetchUserActivity();


    /**
     * Does the backend allow grouping the Users into Groups and can that be pulled?
     */
    boolean canFetchGroups();

    /**
     * Does the backend allow to tag assets with a status?
     * @return
     */
    boolean canFetchAssetStatus();

    /**
     * Does the backend allow the asset status to be changed.
     */
    boolean canChangeAssetStatus();

    /**
     * Does the backend support fetching maintenance records for Assets?
     * @return
     */
    boolean canFetchMaintenanceRecords();

    /**
     * Does the backend support checking out an asset while the asset is currently checked out?
     * If false the asset will be checked in first
     * @return
     */
    boolean canCheckoutsOverlap();

}
