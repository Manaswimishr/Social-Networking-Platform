package com.socialnetwork;

import com.socialnetwork.model.User;
import com.socialnetwork.model.Post;
import com.socialnetwork.service.AuthService;
import com.socialnetwork.service.PostService;
import com.socialnetwork.service.FriendService;
import com.socialnetwork.service.MessageService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MainApp {
    private static final AuthService auth = new AuthService();
    private static final PostService postService = new PostService();
    private static final FriendService friendService = new FriendService();
    private static final MessageService messageService = new MessageService();

    private static User currentUser = null;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            if (currentUser == null) {
                System.out.println("\n1) Signup  2) Login  3) Exit");
                System.out.print("Choose: ");
                String c = sc.nextLine().trim();
                switch (c) {
                    case "1": doSignup(sc);
                    case "2" : doLogin(sc);
                    case "3" : {
                        System.out.println("Bye");
                        return;
                    }
                    default:  System.out.println("Invalid");
                }
            } else {
                System.out.println("\nLogged in as: " + currentUser.getUsername());
                System.out.println("1) Create Post 2) View My Posts 3) Send Friend Request 4) Accept Request 5) Send Message 6) View Conversation 7) Logout");
                System.out.print("Choose: ");
                String c = sc.nextLine().trim();
                switch (c) {
                    case "1": createPost(sc);
                    case "2":  viewPosts();
                    case "3":  sendFriendRequest(sc);
                    case "4":  acceptFriendRequest(sc);
                    case "5":  sendMessage(sc);
                    case "6":  viewConversation(sc);
                    case "7":  {
                        currentUser = null;
                        System.out.println("Logged out");
                    }
                    default: System.out.println("Invalid");
                }
            }
        }
    }

    private static void doSignup(Scanner sc) {
        System.out.print("username: ");
        String username = sc.nextLine().trim();
        System.out.print("email: ");
        String email = sc.nextLine().trim();
        System.out.print("password: ");
        String password = sc.nextLine().trim();

        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        boolean ok = auth.signup(u, password);
        System.out.println(ok ? "Signup success" : "Signup failed (maybe duplicate)");
    }

    private static void doLogin(Scanner sc) {
        System.out.print("username: ");
        String username = sc.nextLine().trim();
        System.out.print("password: ");
        String password = sc.nextLine().trim();
        Optional<User> ou = auth.login(username, password);
        if (ou.isPresent()) {
            currentUser = ou.get();
            System.out.println("Welcome " + currentUser.getUsername());
        } else System.out.println("Login failed");
    }

    private static void createPost(Scanner sc) {
        System.out.print("Post content: ");
        String content = sc.nextLine().trim();
        boolean ok = postService.createPost(currentUser.getUserId(), content);
        System.out.println(ok ? "Posted." : "Failed to post.");
    }

    private static void viewPosts() {
        List<Post> ps = postService.getPostsByUser(currentUser.getUserId());
        if (ps.isEmpty()) { System.out.println("No posts"); return; }
        for (Post p : ps) {
            System.out.println("-- Post #" + p.getPostId() + " @" + p.getCreatedAt() + " --\n" + p.getContent());
        }
    }

    private static void sendFriendRequest(Scanner sc) {
        System.out.print("Enter receiver user id: ");
        int rid = Integer.parseInt(sc.nextLine().trim());
        boolean ok = friendService.sendRequest(currentUser.getUserId(), rid);
        System.out.println(ok ? "Request sent" : "Failed");
    }

    private static void acceptFriendRequest(Scanner sc) {
        System.out.print("Enter requester user id: ");
        int reqId = Integer.parseInt(sc.nextLine().trim());
        boolean ok = friendService.acceptRequest(reqId, currentUser.getUserId());
        System.out.println(ok ? "Accepted" : "Failed");
    }

    private static void sendMessage(Scanner sc) {
        System.out.print("Enter receiver id: ");
        int rid = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Message: ");
        String msg = sc.nextLine().trim();
        boolean ok = messageService.sendMessage(currentUser.getUserId(), rid, msg);
        System.out.println(ok ? "Sent" : "Failed");
    }

    private static void viewConversation(Scanner sc) {
        System.out.print("Enter other user id: ");
        int other = Integer.parseInt(sc.nextLine().trim());
        List<com.socialnetwork.model.Message> conv = messageService.getConversation(currentUser.getUserId(), other);
        if (conv.isEmpty()) { System.out.println("No messages"); return; }
        for (com.socialnetwork.model.Message m : conv) {
            String prefix = m.getSenderId() == currentUser.getUserId() ? "You: " : ("User" + m.getSenderId() + ": ");
            System.out.println(prefix + m.getMessageText() + " (" + m.getSentAt() + ")");
        }
    }
}
