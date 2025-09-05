package edu.uncc.assessment05.fragments.products;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import edu.uncc.assessment05.Podcast;
import edu.uncc.assessment05.R;
import edu.uncc.assessment05.databinding.FragmentPodcastsBinding;
import edu.uncc.assessment05.databinding.ProductListItemBinding;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Picasso;

public class PodcastsFragment extends Fragment {

    ArrayList<Podcast> podcasts = new ArrayList<>();

    public PodcastsFragment() {
        // Required empty public constructor
    }

    FragmentPodcastsBinding binding;

    PodcastAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPodcastsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    FirebaseAuth mAuth = FirebaseAuth.getInstance();

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getActivity().setTitle("Podcasts");

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.main_menu, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                if(menuItem.getItemId() == R.id.goto_favorites_action){
                    mListener.gotoFavorites();
                    return true;
                } else if(menuItem.getItemId() == R.id.logout_action){
                    mListener.logout();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        adapter = new PodcastAdapter();
        binding.recyclerView.setAdapter(adapter);
        getPodcasts();

    }

    private final OkHttpClient client = new OkHttpClient();

    void getPodcasts() {
        Request request = new Request.Builder()
                .url("https://www.theappsdr.com/design.json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {

            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String body = response.body().string();
                    //Log.d("TAG", "onResponse: " + body);
                    try {
                        JSONObject rootJson = new JSONObject(body);
                        JSONArray resultsArray = rootJson.getJSONArray("results");
                        podcasts.clear();
                        for (int i = 0; i < resultsArray.length(); i++) {
                            JSONObject podcastJson = resultsArray.getJSONObject(i);
                            Podcast podcast = new Podcast(podcastJson);
                            podcasts.add(podcast);
                            Log.d("TAG", "onResponse: " + podcast.toString());
                        }
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                adapter.notifyDataSetChanged();
                            }
                        });
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    String body = response.body().string();
                    Log.d("TAG", "onResponseFail: " + body);
                }
            }
        });
    }

    class PodcastAdapter extends RecyclerView.Adapter<PodcastAdapter.PodcastViewHolder> {

        @NonNull
        @Override
        public PodcastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new PodcastViewHolder(ProductListItemBinding.inflate(getLayoutInflater(), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull PodcastViewHolder holder, int position) {
            Podcast podcast = podcasts.get(position);
            holder.setUpUI(podcast);
        }

        @Override
        public int getItemCount() {
            return podcasts.size();
        }

        class PodcastViewHolder extends RecyclerView.ViewHolder {
            ProductListItemBinding mBinding;
            Podcast mPodcast;
            public PodcastViewHolder(ProductListItemBinding itemBinding) {
                super(itemBinding.getRoot());
                mBinding = itemBinding;
            }

            public void setUpUI(Podcast podcast) {
                this.mPodcast = podcast;
                mBinding = ProductListItemBinding.bind(itemView);
                mBinding.textViewArtist.setText(mPodcast.getArtistName());
                mBinding.textViewName.setText(mPodcast.getCollectionName());
                mBinding.textViewDate.setText(mPodcast.getReleaseDate());
                mBinding.textViewGenres.setText(String.join(", ", mPodcast.getGenres()));
                Picasso.get().load(mPodcast.getArtworkUrl100()).into(mBinding.imageViewIcon);

                mBinding.imageViewAdd.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        FirebaseFirestore db = FirebaseFirestore.getInstance();

                        // Query Firestore to see if this podcast already exists
                        db.collection("users").document(mAuth.getCurrentUser().getUid()).collection("podcasts")
                                .whereEqualTo("collectionName", podcast.getCollectionName())
                                .whereEqualTo("artistName", podcast.getArtistName())
                                .get()
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        if (task.getResult().isEmpty()) {
                                            // No duplicate found, safe to add
                                            DocumentReference docRef = db.collection("users").document(mAuth.getCurrentUser().getUid())
                                                    .collection("podcasts").document();

                                            HashMap<String, Object> data = new HashMap<>();
                                            data.put("artistName", podcast.getArtistName());
                                            data.put("collectionName", podcast.getCollectionName());
                                            data.put("artworkUrl100", podcast.getArtworkUrl100());
                                            data.put("releaseDate", podcast.getReleaseDate());
                                            data.put("podcast_id", docRef.getId());
                                            data.put("genres", podcast.getGenres());

                                            docRef.set(data).addOnCompleteListener(setTask -> {
                                                if (setTask.isSuccessful()) {
                                                    Toast.makeText(itemView.getContext(), "Podcast added", Toast.LENGTH_SHORT).show();
                                                    Log.d("demo", "Podcast added successfully");
                                                } else {
                                                    Toast.makeText(itemView.getContext(), "Error creating podcast", Toast.LENGTH_SHORT).show();
                                                    Log.d("demo", "set error: " + setTask.getException().getLocalizedMessage());
                                                }
                                            });
                                        } else {
                                            // Duplicate found
                                            Toast.makeText(itemView.getContext(), "Podcast already exists", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        Toast.makeText(itemView.getContext(), "Failed to check for duplicates", Toast.LENGTH_SHORT).show();
                                        Log.d("demo", "query error: " + task.getException().getLocalizedMessage());
                                    }
                                });
                    }
                });
            }
        }
    }

    PodcastsListener mListener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof PodcastsListener) {
            mListener = (PodcastsListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement PodcastsListener");
        }
    }

    public interface PodcastsListener {
        void gotoFavorites();
        void logout();
    }
}