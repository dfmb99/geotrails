import React, {FC, useEffect, useState} from 'react';
import './Leaderboard.css'
import {connect} from "react-redux";
import {feedbackToProps, StateProps, stateToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import {AllUsersOrder, User} from "../../../http/httpTypes";
import {
    Avatar, Button, Dialog, DialogActions, DialogContent, DialogContentText, DialogTitle, IconButton,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableFooter,
    TableHead, TablePagination,
    TableRow
} from "@material-ui/core";
import TablePaginationActions from "../../../utils/Utils";
import {getUser, getUsers, getUsersDir} from "../../../http/http";
import {FaCrown} from "react-icons/all";
import Badge from "@material-ui/core/Badge";
import {GoSearch} from "react-icons/go";
import TextField from "@material-ui/core/TextField";

interface IProps extends StateProps, RouteComponentProps<any> {
}

const Leaderboard: FC<IProps> = (props) => {

    const [users, setUsers] = useState<User[]>([])
    const [page, setPage] = useState<number>(0)
    const [elements, setElements] = useState<number>(10)
    const [value, setValue] = useState<AllUsersOrder>( {by: '', value: '', order: 'score'})
    const [total, setTotal] = useState<number>(0)
    const [searchDialog, setSearchDialog] = useState<boolean>(false)
    const [userDialog, setUserDialog] = useState<boolean>(false)
    const [searchInput, setSearchInput] = useState<string>('')
    const [user, setUser]= useState<User>({
        username: '',
        name: '',
        email: '',
        password: '',
        photo: '',
        start:'',
        score: -1,
        role: 0
    })



    useEffect(() => {
        if(props.token !== '')
            getUsersDir(props.token, page, elements, value, 'DESC', props.idiom.idiom).then(
                response=>{
                    setUsers(response.data.content)
                    setTotal(response.data.total)
                    console.log(response.data.content)
                    console.log(value)
                }
            )
    }, [props.token, page, elements, value])

    const changePage = (event: React.MouseEvent<HTMLButtonElement> | null, page: number) => {
        setPage(page)
    }

    const changePageSize = (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setElements(parseInt(event.target.value, 10))
    }

    const searchHandler = () => {
        if(searchInput !== '') {
            getUser(props.token, searchInput, props.idiom.idiom ).then(
                response=>{
                    setUser(response.data)
                    console.log(response.data)
                    setUserDialog(true)
                }, err=>{
                    if(err.status === 404)
                        props.setFeedback({type: "error", isOpen: true, message: 'Esse utilizador não existe'})

                }
            )
            setSearchDialog(false)
            console.log("search")
        }
    }

    const searchInputHandler = (event:any) => {
        setSearchInput(event.currentTarget.value)
    }

  return (
    <div>
        <h2  className='leaderboard-title-wrapper'>Leaderboard</h2>

        {users.length !==0 ?
        <div className='podium'>
            <div className='podium-place-wrapper'>
                <p className='podium-names'>1º</p>
                <p className='podium-names'>2º</p>
                <p className='podium-names' style={{marginLeft: "3%"}}>3º</p>
            </div>

            <div className='podium-avatar-wrapper'>
                <div>
                    <Badge style={{ transform:"scale(4)", marginLeft: "10%"}}
                        overlap="circle"
                        anchorOrigin={{
                            vertical: 'top',
                            horizontal: 'right',
                        }}
                        badgeContent={<FaCrown className='first-place-icon'/>}
                    >
                        <Avatar style={{  border: "0.05vh solid #3e8e41"}} src={users[0].photo} />
                    </Badge>
                    <p className='podium-names'>{users[0].username}</p>
                </div>
                <div>
                    <Avatar className='avatar' style={{ marginLeft: "30%", transform:"scale(3)"}} src={users[1].photo}/>
                    <p className='podium-names'>{users[1].username}</p>
                </div>
                <div>
                    <Avatar className='avatar'  style={{ transform:"scale(2.5)", marginLeft: "25%"}} src={users[2].photo}/>
                    <p className='podium-names' style={{marginLeft: "-15%"}}>{users[2].username}</p>
                </div>
            </div>


        </div>

        :null}


        <h4  className='leaderboard-table-title-wrapper'>{props.idiom.leaderboard.scoresTitle}</h4>
        <Paper className='wrapper-users'>
            <Table stickyHeader>
                <TableHead>
                    <TableRow className='table-scores-head-cells-wrapper'>
                        <TableCell style={{minWidth: '5%'}}>{props.idiom.leaderboard.place}</TableCell>
                        <TableCell>{props.idiom.leaderboard.user}
                            <IconButton style={{outline: 'none'}}>
                                <GoSearch className='search-icon' onClick={() => setSearchDialog(true)}/>
                            </IconButton>
                        </TableCell>
                        <TableCell>{props.idiom.leaderboard.scores}</TableCell>

                    </TableRow>
                </TableHead>
                <TableBody>
                    {users.map((u:User, i:number) =>(
                        <TableRow className='general-scores-table-cell-wrapper'>
                            <TableCell>{(elements*page)+(i +1)}º</TableCell>
                            <TableCell>
                                <TableCell style={{borderBottom:"none"}}><Avatar  className='profile-icon' src={u.photo}/></TableCell>
                                <TableCell style={{borderBottom:"none", fontSize:"15px"}}>{u.username}</TableCell>
                            </TableCell>

                            <TableCell><b>{u.score}</b></TableCell>

                        </TableRow>
                    ))}
                </TableBody>
                <TableFooter>
                    <TableRow className='table-scores-head-cells-wrapper'>
                        <TablePagination onChangePage={changePage} count={total} rowsPerPage={elements} page={page}
                                         rowsPerPageOptions={[10, 20, 25]} onChangeRowsPerPage={changePageSize}
                                         labelRowsPerPage={props.idiom.allUsers.usersPerPage} colSpan={10}
                                         ActionsComponent={TablePaginationActions}/>

                    </TableRow>

                </TableFooter>
            </Table>
        </Paper>

        <div className = "search-user-wrapper">
            <Dialog open={searchDialog} keepMounted onClose={() => setSearchDialog(false)}>
                <DialogTitle>{props.idiom.allUsers.searchUser}</ DialogTitle>
                <DialogContent>
                    <DialogContentText>{props.idiom.allUsers.nameSearch}</ DialogContentText>
                    <TextField id='user' label={props.idiom.leaderboard.search} onChange={(event: any) => searchInputHandler(event)}></TextField>
                </DialogContent>
                <DialogActions>
                    <Button variant="contained" style={{backgroundColor: "#3e8e41"}}
                            onClick={searchHandler}>{props.idiom.allUsers.search}</Button>
                </DialogActions>
            </Dialog>
        </div>

        <Dialog open={userDialog} keepMounted onClose={() => setUserDialog(false)} className='user-dialog-wrapper'>
            <DialogTitle>{user.username}</ DialogTitle>
            <DialogContent style={{ marginTop:"1vh"}} className='user-dialog-content-wrapper'>
                <Avatar src={user.photo} variant="rounded" className='user-dialog-avatar-wrapper' />
                <div>
                    <b>{props.idiom.leaderboard.name}: </b>{user.name}<p/>
                    <b>{props.idiom.leaderboard.email}: </b>{user.email}<p/>
                    <b>{props.idiom.leaderboard.score}: </b>{user.score}<p/>
                </div>
            </DialogContent>
            <DialogActions>
                <Button variant="contained" style={{backgroundColor: "#3e8e41"}}
                        onClick={() => setUserDialog(false)}>{props.idiom.leaderboard.close}</Button>
            </DialogActions>
        </Dialog>

    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Leaderboard);
