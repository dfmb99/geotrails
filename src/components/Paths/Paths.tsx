import React, {FC, useCallback, useEffect, useState} from 'react';
import "./Paths.css";
import {dispatchToProps, stateToProps, StoreProps} from "../../../src/store/appStore";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";
import {Path} from "../../http/httpTypes";
import {addFav, delPath, getCloseby, getFavs, getPaths, removeFav} from "../../http/http";
import Logotipo from "../../assets/Logotipo.svg"
import {
    Avatar,
    Button,
    Card,
    CardActions,
    CardContent,
    CardHeader,
    CardMedia,
    Collapse,
    IconButton,
    TextField,
    Tooltip
} from "@material-ui/core";
import GeneralServices from './../../services/GeneralServices.json'
import {
    MdArrowForward,
    MdDelete, MdExplore,
    MdExpandMore, MdExpandLess,
    MdFavorite, MdFavoriteBorder, MdNoteAdd
} from "react-icons/md";
import {Dropdown, Form} from 'react-bootstrap';
import ButtonGroup from "@material-ui/core/ButtonGroup";
import AddPathQuiz from "../Quizzes/AddPathQuiz/AddPathQuiz";
import {BsPencilSquare} from "react-icons/bs";
import AreYouSure from "../../utils/AreYouSure";

interface IProps extends RouteComponentProps<any>, StoreProps {

}

export interface ICard {
    expand: boolean
    title: string
}

export interface ICoords {
    lat: number
    lng: number
}

const Paths: FC<IProps> = (props) => {

    const [MINE,SETMINE] = useState<string>(props.idiom.paths.mine)
    const [ALL,SETALL] = useState<string>(props.idiom.paths.all)
    const [TOP,SETTOP] = useState<string>(props.idiom.paths.top)
    const [FAVS,SETFAVS] = useState<string>(props.idiom.paths.favs)
    const [NEAR,SETNEAR] = useState<string>(props.idiom.paths.near)

    const [paths, setPaths] = useState<Path[]>([])
    const [search, setSearch] = useState<string>('')
    const [deleted, setDeleted] = useState<number>(-1)
    const [expanded, setExpanded] = useState<ICard>({expand: false, title: ''});
    const [page, setPage] = useState<number>(0)
    const [totalPage, setTotalPage] = useState<number>(0)
    const [get, setGet] = useState<string>(MINE)
    const [elements, setElements] = useState<number>(9)
    const [openNewQuestion, setOpenNewQuestion] = useState<boolean>(false);
    const [clickPath, setClickPath] = useState<Path>({
        id: 0, owner: props.user, title: "", topics: [],
        points: [], diff: 0, euclidean: 0, messages: [], riskZones: [], favourite: false,
        completed: []
    });
    const [location, setLocation] = useState<ICoords>({lat: -1, lng: -1})
    const [distance, setDistance] = useState<number>(20)
    const [youSure, setYouSure] = useState<boolean>(false)
    const [isTimeout, setIsTimeout] = useState<boolean>(false)

    useEffect(() => {
        if (props.token !== '' && !openNewQuestion) {
            if (location.lat === -1 && location.lng === -1)
                seeAll(0)
            else if (paths.length === 0)
                seeNear(0)
        }
    }, [props.token, openNewQuestion, location])
    useEffect(()=>{
        if(get === MINE){
            setGet(props.idiom.paths.mine)
        }else if(get ===ALL) {
            setGet(props.idiom.paths.all)
        }else if(get === FAVS){
            setGet(props.idiom.paths.favs)
        }else if(get === NEAR){
            setGet(props.idiom.paths.near)
        }else if(get ===TOP){
            setGet(props.idiom.paths.top)
        }
        SETMINE(props.idiom.paths.mine);
        SETALL(props.idiom.paths.all);
        SETFAVS(props.idiom.paths.favs)
        SETNEAR(props.idiom.paths.near);
        SETTOP(props.idiom.paths.top)

    },[props.idiom])

    const newQuestion = (p: Path) => {
        setOpenNewQuestion(true)
        setClickPath(p);
    }

    useEffect(() => {
        if (props.token !== '') {
            getLocation()
        }
    }, [props.token])


    const handleTextfield = (event: any) => {
        setSearch(event.target.value)
    }

    const handleSearch = () => {
        if (search !== '' && search !== undefined)
            getPaths(props.token, 'title', search, 'owner', null, page, elements, props.idiom.idiom).then(
                response => {
                    setPaths(response.data.content)
                }
            )
        else seeAll(0)
        setIsTimeout(true)
    }

    const handleButton = (id: number) => {
        props.history.push(GeneralServices.paths.map + "/" + id)
    }

    const createNew = () => {
        props.history.push(GeneralServices.paths.map)
    }

    const deletePath = (index: number) => {
        setYouSure(true)
        setDeleted(index)
    }

    const addFavorite = (id: number, i: number) => {
        if (props.token !== '')
            addFav(props.token, props.user, id, props.idiom.idiom).then(
                response => {
                    let p = [...paths]
                    p[i].favourite = true
                    setPaths(p)
                    props.setFeedback({type: "success", isOpen: true, message: props.idiom.path.addFav})
                },
                err => {
                }
            )
    }

    const delFavorite = (id: number, i: number) => {
        if (props.token !== '')
            removeFav(props.token, props.user, id, props.idiom.idiom).then(
                response => {
                    let p = [...paths]
                    p[i].favourite = false
                    setPaths(p)
                    if (get === FAVS)
                        setDeleted(i)
                    props.setFeedback({type: "success", isOpen: true, message: props.idiom.path.delFav})
                },
                err => {
                }
            )
    }

    const seeMine = (p: number) => {
        setGet(MINE)
        if (p >= 0)
            getPaths(props.token, 'owner', props.user, 'title', null, p, elements, props.idiom.idiom).then(
                response => {
                    let list :Path[]
                    if(p===0)
                        list= []
                    else
                        list = paths
                    let newList = response.data.content
                    list = list.concat(newList)
                    setPaths(list)
                    setPage(p)
                    setTotalPage(response.data.totalPages)
                }
            )
        setIsTimeout(true)
    }

    const seeAll = (p: number) => {
        setGet(ALL)
        if (p >= 0) {
            getPaths(props.token, null, '', 'owner', null, p, elements, props.idiom.idiom).then(
                response => {
                    let list :Path[]
                    if(p===0)
                        list= []
                    else
                        list = paths
                    let newList = response.data.content
                    list = list.concat(newList)
                    setPaths(list)
                    setPage(p)
                    setTotalPage(response.data.totalPages)
                }
            )
        }
        setIsTimeout(true)
    }

    const seeTop = (p: number) => {
        setGet(TOP)
        if (p >= 0)
            getPaths(props.token, null, '', 'rating', 'DESC', p, elements, props.idiom.idiom).then(
                response => {
                    let list :Path[]
                    if(p===0)
                        list= []
                    else
                        list = paths
                    let newList = response.data.content
                    list = list.concat(newList)
                    setPaths(list)
                    setPage(p)
                    setTotalPage(response.data.totalPages)
                }
            )
        setIsTimeout(true)
    }

    const seeFav = (p: number) => {
        setGet(FAVS)
        if (p >= 0)
            getFavs(props.token, props.user, p, elements, props.idiom.idiom).then(
                response => {
                    let list :Path[]
                    if(p===0)
                        list= []
                    else
                        list = paths
                    let newList = response.data.content
                    list = list.concat(newList)
                    setPaths(list)
                    setPage(p)
                    setTotalPage(response.data.totalPages)
                }
            )
        setIsTimeout(true)
    }

    const seeNear = (p: number) => {
        setGet(NEAR)
        if (p >= 0)
            getCloseby(props.token, p, elements, location.lat, location.lng, distance, props.idiom.idiom).then(
                response => {
                    let list :Path[]
                    if(p===0)
                        list= []
                    else
                        list = paths
                    let newList = response.data
                    list = list.concat(newList)
                    setPaths(list)
                    setTotalPage(1)
                }
            )
        setIsTimeout(true)
    }

    const handleExpandClick = (t: string) => {
        setExpanded({expand: !expanded.expand, title: t});
    };

    const getDiff = (diff: number) => {
        switch (diff) {
            case 1:
                return props.idiom.path.diffEasy
            case 2:
                return props.idiom.path.diffMedium
            case 3:
                return props.idiom.path.diffHard

        }
    }

    const asString = (array: string[]): string => {
        let result: string = ''
        array.forEach((s) => {
            result += s + ', '
        })
        result = result.substring(0, result.length - 2)
        return result
    }

    const changePage = (p: number) => {
        switch (get) {
            case MINE:
                seeMine(p)
                break;
            case ALL:
                seeAll(p)
                break;
            case TOP:
                seeTop(p)
                break;
            case NEAR:
                seeNear(p)
                break;
            case FAVS:
                seeFav(p)
                break;
        }
    }

    const newQuestionCallbackFunction = useCallback(
        (callbackInfo: any) => {
            if (callbackInfo === 'forgot') {
                setOpenNewQuestion(false)
                setClickPath({
                    id: 0, owner: props.user, title: "", topics: [],
                    points: [], diff: 0, euclidean: 0, messages: [], riskZones: [], favourite: false,
                    completed: []
                })
                props.setFeedback({isOpen: true, type: "warning", message: props.idiom.paths.quizCancel})
            } else if (callbackInfo === 'success') {
                setOpenNewQuestion(false)
                setClickPath({
                    id: 0, owner: props.user, title: "", topics: [],
                    points: [], diff: 0, euclidean: 0, messages: [], riskZones: [], favourite: false,
                    completed: []
                })
                props.setFeedback({isOpen: true, type: "success", message: props.idiom.paths.quizSuccess})
            } else
                setOpenNewQuestion(true)
        }, [openNewQuestion])


    const getLocation = () => {
        if (!!navigator.geolocation) {
            navigator.geolocation.getCurrentPosition((position) => {
                    setLocation({lat: position.coords.latitude, lng: position.coords.longitude});
                },
                (err) => {
                    props.setFeedback({type: "error", isOpen: true, message: props.idiom.paths.errorGeolocalization})
                    setLocation({lat: -1, lng: -1});
                }
            );
        } else {
            props.setFeedback({type: "error", isOpen: true, message: props.idiom.paths.noGeolocalization})
        }
    }

    const changeSearchDist = (event: any) => {
        setDistance(event.target.value)
    }

    const solvePathQuiz = (p: Path) => {
        props.history.push(GeneralServices.paths.quizz + "/" + p.quizId)
    }

    const sureCallbackFunction = useCallback(
        (sure: boolean) => {
            setYouSure(false)
            if (props.token !== '' && sure) {
                delPath(props.token, paths[deleted].id, props.idiom.idiom).then(
                    response => {
                        props.setFeedback({type: "success", isOpen: true, message: props.idiom.paths.deleted})
                    },
                    err => {
                    }
                )
                setPaths(paths.filter((p, i) => i !== deleted))
                setDeleted(-1)
            }
        }, [props.token]
    )

    useEffect(() => {
        if(isTimeout)
            setTimeout(() => setIsTimeout(false), 3000)
    }, [isTimeout])

    return (
        <div className="paths-wrapper">
            <p className='welcome-wrapper'>{props.idiom.paths.welcome}</p>
            <div className='paths-input-wrapper'>
                <TextField disabled={isTimeout} onChange={handleTextfield} className='textfield-input-wrapper'
                           label={props.idiom.paths.search}/>
                <Button disabled={isTimeout} onClick={handleSearch} className='button-input-wrapper'>{props.idiom.paths.doSearch}</Button>

                <Dropdown disabled={isTimeout} as={ButtonGroup}>
                    <Dropdown.Toggle id="dropdown-item-button" className='drop-menu-wrapper'>{get}</Dropdown.Toggle>
                    <Dropdown.Menu className='drop-menu-buttons'>
                        <Dropdown.Item as="button" onClick={() => seeMine(0)}>{MINE}</Dropdown.Item>
                        <Dropdown.Item as="button" onClick={() => seeNear(0)}>{NEAR}</Dropdown.Item>
                        <Dropdown.Item as="button" onClick={() => seeFav(0)}>{FAVS}</Dropdown.Item>
                        <Dropdown.Item as="button" onClick={() => seeTop(0)}>{TOP}</Dropdown.Item>
                        <Dropdown.Item as="button" onClick={() => seeAll(0)}>{ALL}</Dropdown.Item>
                    </Dropdown.Menu>
                </Dropdown>

                <Button onClick={createNew} className='button-input-wrapper'>{props.idiom.paths.create}</Button>
            </div>

            {get === NEAR ?
                <div className='distance-wrapper'>
                    <Form.Label>{props.idiom.paths.searchDist} </Form.Label>
                    <Form.Group className='distance-input-form' controlId="distance">
                        <div style={{width: "7vw", height: "5%", marginTop: "-1vh"}}>
                            <Form.Control type="number" min="1" value={distance}
                                          onChange={(event: any) => changeSearchDist(event)}
                            />
                        </div>
                    </Form.Group>
                    <b>km</b>
                    <Button className='distance-button-wrapper' onClick={() => seeNear(0)} variant='outlined'>
                        {props.idiom.paths.search2}</Button>
                </div>
                :
                null
            }

            <div className='cards-wrapper'>
                {paths.map((p: Path, index: number) => (
                    <Card className='card-wrapper'>

                        <CardHeader
                            avatar={
                                <Avatar aria-label="recipe" className='card-header-avatar-wrapper'
                                        style={{backgroundColor: "#3e8e41"}}>
                                    {p.owner.charAt(0)}
                                </Avatar>
                            }
                            title={
                                <h6 className='card-header-title-wrapper'>
                                    {p.title}
                                </h6>
                            }
                            subheader={p.owner}

                            action={
                                <>
                                    {props.user === p.owner && p.quizId === undefined ?
                                        <Tooltip title={props.idiom.paths.quiz}>
                                            <Button className={'fav-button'}
                                                    onClick={() => newQuestion(p)}><MdNoteAdd></MdNoteAdd></Button>
                                        </Tooltip>
                                        : p.quizId !== undefined && props.user !== p.owner ?
                                            <Tooltip title={props.idiom.paths.answer}>
                                                <Button className={'fav-button'}
                                                        onClick={() => solvePathQuiz(p)}><BsPencilSquare></BsPencilSquare></Button>
                                            </Tooltip>
                                            : null}
                                    <Button className='fav-button'>
                                        {!p.favourite ?
                                            <MdFavoriteBorder className='icon-button'
                                                              onClick={() => addFavorite(p.id, index)}/>
                                            :
                                            <MdFavorite className='icon-button' style={{color: "red"}}
                                                        onClick={() => delFavorite(p.id, index)}/>
                                        }
                                    </Button>
                                </>
                            }
                        >
                        </CardHeader>
                        <CardMedia className='card-media' title={p.title}
                                   image={p.photos !== undefined ? p.photos[0] : Logotipo}/>
                        <CardContent className='card-content-wrapper'>
                            <b>{props.idiom.path.distance}: </b>
                            {p.euclidean !== undefined ?
                                <>
                                    {p.euclidean.toFixed(2)} km
                                </>
                                :
                                null}<p/>

                            <b>{props.idiom.path.rating}: </b> {p.rating !== undefined ? p.rating : '-'} <p/>
                            <div className='card-topics-wrapper'>
                                <b>{props.idiom.path.topics}: </b>
                                {asString(p.topics)}<p/>
                            </div>

                            <Collapse in={expanded.expand && expanded.title === p.title}
                                      unmountOnExit>
                                <CardContent>
                                    <div className='card-details-wrapper'>{p.description}</div>
                                    <p/>
                                    <div className='card-diff-wrapper'>
                                        <b>{props.idiom.path.difficulty}: </b> {getDiff(p.diff)}<p/></div>
                                </CardContent>
                            </Collapse>
                            <IconButton className='card-content-collapse-button'
                                        onClick={() => handleExpandClick(p.title)}
                                        aria-expanded={expanded.expand}
                                        aria-label="show more">
                                {expanded.expand && expanded.title === p.title ? <MdExpandLess/> : <MdExpandMore/>}
                            </IconButton>
                        </CardContent>
                        <CardActions disableSpacing className='card-actions-wrapper'>
                            <Button className='go-button-wrapper'
                                    onClick={() => handleButton(p.id)}><MdExplore className='icon-button'/>
                                {props.idiom.path.open}</Button>
                            {props.user === p.owner ?
                                <Button className='go-button-wrapper'
                                        onClick={() => deletePath(index)}><MdDelete className='icon-button'/>
                                    {props.idiom.path.delete}</Button>
                                : null}

                        </CardActions>
                    </Card>
                ))}
            </div>
            <div className='paging-wrapper'>
                {totalPage > page + 1 ?
                    <>
                      <Button className='page-wrapper' onClick={() => changePage(page + 1)}>
                      {props.idiom.path.more} <MdArrowForward className='icon-button'/></Button>

                    </>
                    : null}
            </div>
            <AddPathQuiz opened={openNewQuestion} callback={newQuestionCallbackFunction} clickedPath={clickPath}/>
            <AreYouSure open={youSure} message={props.idiom.sure.message} yes={props.idiom.sure.yes}
                        no={props.idiom.sure.no} callback={sureCallbackFunction}/>
        </div>
    );
}

export default connect(stateToProps, dispatchToProps)(Paths)
