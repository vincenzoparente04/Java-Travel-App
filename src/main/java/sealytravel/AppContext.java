package sealytravel;

import persistance.dao.booking.BookingDAO;
import persistance.dao.booking.BookingDAOPostgres;
import persistance.dao.conversation.ConversationDAO;
import persistance.dao.conversation.ConversationDAOPostgres;
import persistance.dao.diary.DiaryDAO;
import persistance.dao.diary.DiaryDAOPostgres;
import persistance.dao.expense.ExpenseDAO;
import persistance.dao.expense.ExpenseDAOPostgres;
import persistance.dao.follow.FollowDAO;
import persistance.dao.follow.FollowDAOPostgres;
import persistance.dao.message.MessageDAO;
import persistance.dao.message.MessageDAOPostgres;
import persistance.dao.post.PostDAO;
import persistance.dao.post.PostDAOPostgres;
import persistance.dao.product.ProductDAO;
import persistance.dao.product.ProductDAOPostgres;
import persistance.dao.schedule.ScheduleDAO;
import persistance.dao.schedule.ScheduleDAOPostgres;
import persistance.dao.user.UserDAO;
import persistance.dao.user.UserDAOPostgres;
import services.BookingService;
import services.CartService;
import services.ChatService;
import services.DiaryService;
import services.ExpenseService;
import services.FeedService;
import services.ProductService;
import services.ScheduleService;
import services.SocialService;
import services.UserService;
import ui.Navigator;
import ui.HomePageController;
import ui.ProfileController;
import ui.booking.BookingController;
import ui.conversation.ConversationListController;
import ui.diary.CreateDiaryController;
import ui.diary.DiaryCardController;
import ui.diary.DiaryModifyController;
import ui.diary.DiaryPageController;
import ui.diary.DiaryReadController;
import ui.expenses.ExpenseDialogController;
import ui.expenses.ExpensesController;
import ui.follow.FollowersController;
import ui.message.ChatroomController;
import ui.product.CartController;
import ui.product.StoreController;
import ui.schedule.CreateScheduleController;
import ui.schedule.ModifyScheduleController;
import ui.schedule.ScheduleController;
import ui.settings.SettingsController;
import ui.social.FeedController;
import ui.user.LoginController;
import ui.user.RegisterController;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Composition root: wires DAOs, services, session and navigation once at startup.
 * Controllers are created here so they receive their dependencies via constructor.
 */
public class AppContext {

    private final Session session = new Session();
    private final Navigator navigator = new Navigator(this::createController);

    private final Map<Class<?>, Supplier<?>> controllers = new HashMap<>();

    public AppContext(DataSource dataSource) {
        UserDAO userDAO = new UserDAOPostgres(dataSource);
        ProductDAO productDAO = new ProductDAOPostgres(dataSource);
        BookingDAO bookingDAO = new BookingDAOPostgres(dataSource);
        DiaryDAO diaryDAO = new DiaryDAOPostgres(dataSource);
        ScheduleDAO scheduleDAO = new ScheduleDAOPostgres(dataSource);
        FollowDAO followDAO = new FollowDAOPostgres(dataSource);
        ConversationDAO conversationDAO = new ConversationDAOPostgres(dataSource);
        MessageDAO messageDAO = new MessageDAOPostgres(dataSource);
        ExpenseDAO expenseDAO = new ExpenseDAOPostgres(dataSource);
        PostDAO postDAO = new PostDAOPostgres(dataSource);

        UserService userService = new UserService(userDAO);
        ProductService productService = new ProductService(productDAO);
        CartService cartService = new CartService();
        BookingService bookingService = new BookingService(bookingDAO);
        DiaryService diaryService = new DiaryService(diaryDAO);
        ScheduleService scheduleService = new ScheduleService(scheduleDAO);
        SocialService socialService = new SocialService(followDAO, userDAO);
        ChatService chatService = new ChatService(conversationDAO, messageDAO, userDAO);
        ExpenseService expenseService = new ExpenseService(expenseDAO);
        FeedService feedService = new FeedService(postDAO);

        controllers.put(LoginController.class, () -> new LoginController(userService, session, navigator));
        controllers.put(RegisterController.class, () -> new RegisterController(userService));
        controllers.put(HomePageController.class, () -> new HomePageController(session, cartService, navigator));
        controllers.put(ProfileController.class, () -> new ProfileController(session, userService));
        controllers.put(SettingsController.class, () -> new SettingsController(session, userService));
        controllers.put(StoreController.class, () -> new StoreController(session, productService, cartService));
        controllers.put(CartController.class, () -> new CartController(session, productService, cartService, bookingService));
        controllers.put(BookingController.class, () -> new BookingController(session, productService, bookingService));
        controllers.put(DiaryPageController.class, () -> new DiaryPageController(session, diaryService, navigator));
        controllers.put(DiaryCardController.class, () -> new DiaryCardController(session, diaryService, navigator));
        controllers.put(CreateDiaryController.class, () -> new CreateDiaryController(session, diaryService));
        controllers.put(DiaryModifyController.class, () -> new DiaryModifyController(session, diaryService));
        controllers.put(DiaryReadController.class, DiaryReadController::new);
        controllers.put(ScheduleController.class, () -> new ScheduleController(session, scheduleService, navigator));
        controllers.put(CreateScheduleController.class, () -> new CreateScheduleController(session, scheduleService));
        controllers.put(ModifyScheduleController.class, () -> new ModifyScheduleController(session, scheduleService));
        controllers.put(ExpensesController.class, () -> new ExpensesController(session, expenseService, navigator));
        controllers.put(ExpenseDialogController.class, () -> new ExpenseDialogController(session, expenseService));
        controllers.put(ConversationListController.class, () -> new ConversationListController(session, chatService, navigator));
        controllers.put(ChatroomController.class, () -> new ChatroomController(session, chatService));
        controllers.put(FollowersController.class, () -> new FollowersController(session, socialService));
        controllers.put(FeedController.class, () -> new FeedController(session, feedService));
    }

    public Object createController(Class<?> type) {
        Supplier<?> supplier = controllers.get(type);
        if (supplier == null) {
            throw new IllegalArgumentException("No controller registered for " + type.getName());
        }
        return supplier.get();
    }

    public Navigator navigator() {
        return navigator;
    }

    public Session session() {
        return session;
    }
}
