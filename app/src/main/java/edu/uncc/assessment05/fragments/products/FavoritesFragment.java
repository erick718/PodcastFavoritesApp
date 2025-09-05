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

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Arrays;

import edu.uncc.assessment05.Podcast;
import edu.uncc.assessment05.R;
import edu.uncc.assessment05.databinding.FavoriteListItemBinding;
import edu.uncc.assessment05.databinding.FragmentFavoritesBinding;

public class FavoritesFragment extends Fragment {

    ArrayList<Podcast> mFavoritePodcasts = new ArrayList<>();

    public FavoritesFragment() {
        // Required empty public constructor
    }
    FragmentFavoritesBinding binding;

    FavoritesAdapter adapter;

    ListenerRegistration listenerRegistration;

    FirebaseAuth mAuth = FirebaseAuth.getInstance();

    FirebaseFirestore db = FirebaseFirestore.getInstance();


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getActivity().setTitle("Favorites");
        binding.buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mListener.doneFavorites();
            }
        });
        adapter = new FavoritesAdapter();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
        listenerRegistration = db.collection("users").document(mAuth.getCurrentUser().getUid()).collection("podcasts").addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.w("TAG", "Listen failed.", error);
                    return;
                }
                mFavoritePodcasts.clear();
                for (QueryDocumentSnapshot document : value) {
                    Podcast podcast = document.toObject(Podcast.class);
                    podcast.setPodcastId(document.getId());
                    mFavoritePodcasts.add(podcast);
                }
                adapter.notifyDataSetChanged();
            }
        });

    }

    class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.FavoritesViewHolder>{
        @NonNull
        @Override
        public FavoritesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            FavoriteListItemBinding itemBinding = FavoriteListItemBinding.inflate(getLayoutInflater(), parent, false);
            return new FavoritesViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull FavoritesViewHolder holder, int position) {
            Podcast favoritePodcast = mFavoritePodcasts.get(position);
            holder.setUpUI(favoritePodcast, position);
        }

        @Override
        public int getItemCount() {
            return mFavoritePodcasts.size();
        }

        class FavoritesViewHolder extends RecyclerView.ViewHolder{
//            FavoriteListItemBinding mBinding;
//
//            Podcast mFavoritePodcast;
//            public FavoritesViewHolder(FavoriteListItemBinding itemBinding) {
//                super(itemBinding.getRoot());
//                mBinding = itemBinding;
//            }
//
//
//            public void setUpUI(Podcast favoritePodcast, int position) {
//                this.mFavoritePodcast = favoritePodcast;
//                mBinding.textViewName.setText(mFavoritePodcast.getArtistName());
//                String genres = String.join(", ", mFavoritePodcast.getGenres());
//                mBinding.textViewGenres.setText(genres);
//                Picasso.get().load(mFavoritePodcast.getArtworkUrl100()).into(mBinding.imageViewIcon);
//
//                mBinding.imageViewDelete.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View v) {
//                        mBinding.imageViewDelete.setOnClickListener(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View v) {
//                                FirebaseFirestore db = FirebaseFirestore.getInstance();
//                                String docId = favoritePodcast.getPodcastId();
//                                if (docId != null) {
//                                    // Remove from Firestore
//                                    db.collection("users")
//                                            .document(mAuth.getCurrentUser().getUid())
//                                            .collection("podcasts")
//                                            .document(docId)
//                                            .delete();
//
//                                    // Remove from list for instant UI feedback
//                                    mFavoritePodcasts.remove(position);
//                                    notifyItemRemoved(position);
//                                } else {
//                                    Log.e("FavoritesFragment", "Podcast ID is null; cannot delete.");
//                                }
//                            }
//                        });
//                    }
//                });
//            }
            FavoriteListItemBinding mBinding;

            public FavoritesViewHolder(FavoriteListItemBinding itemBinding) {
                super(itemBinding.getRoot());
                mBinding = itemBinding;
            }

            public void setUpUI(Podcast favoritePodcast, int position) {
                mBinding.textViewName.setText(favoritePodcast.getCollectionName());
                mBinding.textViewArtist.setText(favoritePodcast.getArtistName());
                mBinding.textViewGenres.setText(String.join(", ", favoritePodcast.getGenres()));
                Picasso.get().load(favoritePodcast.getArtworkUrl100()).into(mBinding.imageViewIcon);

                // Delete button
                mBinding.imageViewDelete.setOnClickListener(v -> {
                    String docId = favoritePodcast.getPodcastId();
                    if (docId != null) {
                        // Remove from Firestore
                        db.collection("users")
                                .document(mAuth.getCurrentUser().getUid())
                                .collection("podcasts")
                                .document(docId)
                                .delete();

                        // Remove from list for instant UI feedback
                        mFavoritePodcasts.remove(position);
                        notifyItemRemoved(position);
                    } else {
                        Log.e("FavoritesFragment", "Podcast ID is null; cannot delete.");
                    }
                });
            }
        }
    }

    FavoritesListener mListener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof FavoritesListener) {
            mListener = (FavoritesListener) context;
        } else {
            throw new ClassCastException(context.toString() + " must implement FavoritesListener");
        }
    }

    public interface FavoritesListener{
        void doneFavorites();
    }
}